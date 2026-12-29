package edu.adu.pharmacy;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class PharmacyController {
    private final Database db;
    private final AuthService auth;
    public PharmacyController(Database db, AuthService auth) { this.db = db; this.auth = auth; }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginInput x) throws SQLException {
        Map<String,Object> session=auth.login(x.username(),x.password());
        return session==null ? ResponseEntity.status(401).body(Map.of("error","Invalid username or password.")) : ResponseEntity.ok(session);
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader(value="X-Auth-Token",required=false) String token) {
        auth.logout(token); return ResponseEntity.ok(Map.of("message","Logged out."));
    }

    @GetMapping("/session")
    public ResponseEntity<?> session(@RequestHeader(value="X-Auth-Token",required=false) String token) {
        AuthService.User u=auth.user(token);
        return u==null ? ResponseEntity.status(401).body(Map.of("error","Session expired.")) : ResponseEntity.ok(Map.of("id",u.id(),"fullName",u.fullName(),"username",u.username(),"role",u.role()));
    }

    @GetMapping("/health")
    public Map<String,Object> health() { return Map.of("status","UP","application","Pharmacy Information System"); }

    @GetMapping("/medicines")
    public List<Map<String,Object>> medicines() throws SQLException {
        List<Map<String,Object>> out = new ArrayList<>();
        try (Connection c=db.connection(); PreparedStatement p=c.prepareStatement(
                "SELECT m.id,m.name,m.barcode,m.unit_price,m.prescription_required,COALESCE(SUM(b.quantity),0) stock FROM medicines m LEFT JOIN batches b ON b.medicine_id=m.id GROUP BY m.id ORDER BY m.name");
             ResultSet r=p.executeQuery()) {
            while(r.next()) out.add(Map.of("id",r.getInt("id"),"name",r.getString("name"),
                "barcode",Objects.toString(r.getString("barcode"),""),"unitPrice",r.getDouble("unit_price"),
                "prescriptionRequired",r.getInt("prescription_required")==1,"stock",r.getInt("stock")));
        }
        return out;
    }

    @PostMapping("/medicines")
    public ResponseEntity<?> addMedicine(@RequestBody MedicineInput x) throws SQLException {
        if (x.name()==null || x.name().isBlank() || x.unitPrice()<0)
            return ResponseEntity.badRequest().body(Map.of("error","Medicine name and non-negative price are required."));
        try(Connection c=db.connection(); PreparedStatement p=c.prepareStatement(
                "INSERT INTO medicines(name,barcode,unit_price,prescription_required) VALUES(?,?,?,?)",Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1,x.name().trim()); p.setString(2,blankToNull(x.barcode())); p.setDouble(3,x.unitPrice());
            p.setInt(4,x.prescriptionRequired()?1:0); p.executeUpdate();
            try(ResultSet k=p.getGeneratedKeys()){ return ResponseEntity.status(201).body(Map.of("id",k.next()?k.getInt(1):0,"message","Medicine created")); }
        } catch(SQLException e) { return ResponseEntity.status(409).body(Map.of("error","Barcode already exists or medicine could not be saved.")); }
    }

    @PutMapping("/medicines/{id}")
    public ResponseEntity<?> updateMedicine(@PathVariable int id,@RequestBody MedicineInput x) throws SQLException {
        if (x.name()==null || x.name().isBlank() || !Double.isFinite(x.unitPrice()) || x.unitPrice()<0)
            return ResponseEntity.badRequest().body(Map.of("error","Medicine name and a non-negative unit price are required."));
        try(Connection c=db.connection(); PreparedStatement p=c.prepareStatement(
                "UPDATE medicines SET name=?,barcode=?,unit_price=?,prescription_required=? WHERE id=?")) {
            p.setString(1,x.name().trim()); p.setString(2,blankToNull(x.barcode())); p.setDouble(3,x.unitPrice());
            p.setInt(4,x.prescriptionRequired()?1:0); p.setInt(5,id);
            return p.executeUpdate()==0?ResponseEntity.notFound().build():ResponseEntity.ok(Map.of("message","Medicine updated"));
        } catch(SQLException e) {
            return ResponseEntity.status(409).body(Map.of("error","Barcode already exists or medicine could not be updated."));
        }
    }

    @GetMapping("/suppliers")
    public List<Map<String,Object>> suppliers() throws SQLException {
        List<Map<String,Object>> out=new ArrayList<>();
        try(Connection c=db.connection(); Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT * FROM suppliers ORDER BY name")) {
            while(r.next()) out.add(Map.of("id",r.getInt("id"),"name",r.getString("name"),
                "phone",Objects.toString(r.getString("phone"),""),"address",Objects.toString(r.getString("address"),"")));
        } return out;
    }

    @PostMapping("/suppliers")
    public ResponseEntity<?> addSupplier(@RequestBody SupplierInput x) throws SQLException {
        if(x.name()==null || x.name().isBlank()) return ResponseEntity.badRequest().body(Map.of("error","Supplier name is required."));
        try(Connection c=db.connection(); PreparedStatement p=c.prepareStatement(
                "INSERT INTO suppliers(name,phone,address) VALUES(?,?,?)",Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1,x.name().trim()); p.setString(2,x.phone()); p.setString(3,x.address()); p.executeUpdate();
            try(ResultSet k=p.getGeneratedKeys()){return ResponseEntity.status(201).body(Map.of("id",k.next()?k.getInt(1):0));}
        }
    }

    @PostMapping("/batches")
    public ResponseEntity<?> addBatch(@RequestBody BatchInput x) throws SQLException {
        if(x.quantity()<=0 || x.batchNumber()==null || x.batchNumber().isBlank() ||
           x.expiryDate()==null || !LocalDate.parse(x.expiryDate()).isAfter(LocalDate.now()))
            return ResponseEntity.badRequest().body(Map.of("error","Batch number, positive quantity and future expiry date are required."));
        try(Connection c=db.connection(); PreparedStatement p=c.prepareStatement(
                "INSERT INTO batches(medicine_id,batch_number,quantity,expiry_date,purchase_price) VALUES(?,?,?,?,?)")) {
            p.setInt(1,x.medicineId()); p.setString(2,x.batchNumber()); p.setInt(3,x.quantity());
            p.setString(4,x.expiryDate()); p.setDouble(5,x.purchasePrice()); p.executeUpdate();
            return ResponseEntity.status(201).body(Map.of("message","Batch received"));
        } catch(SQLException e) { return ResponseEntity.badRequest().body(Map.of("error","Medicine not found or duplicate batch number.")); }
    }

    @PostMapping("/purchases")
    public ResponseEntity<?> recordPurchase(@RequestBody PurchaseInput x) throws SQLException {
        if (x.supplierId() <= 0 || x.items() == null || x.items().isEmpty())
            return ResponseEntity.badRequest().body(Map.of("error", "Select a supplier and add at least one purchase item."));
        try (Connection c = db.connection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement p = c.prepareStatement("SELECT id FROM suppliers WHERE id=?")) {
                    p.setInt(1, x.supplierId());
                    try (ResultSet r = p.executeQuery()) { if (!r.next()) throw new IllegalArgumentException("Supplier not found."); }
                }
                double total = 0;
                for (PurchaseLine line : x.items()) {
                    if (line.medicineId() <= 0 || line.quantity() <= 0 || line.unitCost() < 0 ||
                        !Double.isFinite(line.unitCost()) || line.batchNumber() == null || line.batchNumber().isBlank() ||
                        line.expiryDate() == null || !LocalDate.parse(line.expiryDate()).isAfter(LocalDate.now()))
                        throw new IllegalArgumentException("Each item needs a medicine, positive quantity, non-negative cost, batch number and future expiry date.");
                    try (PreparedStatement p = c.prepareStatement("SELECT id FROM medicines WHERE id=?")) {
                        p.setInt(1, line.medicineId());
                        try (ResultSet r = p.executeQuery()) { if (!r.next()) throw new IllegalArgumentException("Medicine not found: " + line.medicineId()); }
                    }
                    total += line.quantity() * line.unitCost();
                }
                int purchaseId;
                try (PreparedStatement p = c.prepareStatement("INSERT INTO purchases(supplier_id,purchase_date,total_cost) VALUES(?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
                    p.setInt(1, x.supplierId());
                    p.setString(2, x.purchaseDate() == null || x.purchaseDate().isBlank() ? LocalDate.now().toString() : x.purchaseDate());
                    p.setDouble(3, total); p.executeUpdate();
                    try (ResultSet k = p.getGeneratedKeys()) { if (!k.next()) throw new SQLException("Purchase ID was not generated."); purchaseId = k.getInt(1); }
                }
                for (PurchaseLine line : x.items()) {
                    try (PreparedStatement p = c.prepareStatement("INSERT INTO purchase_items(purchase_id,medicine_id,batch_number,quantity,unit_cost,expiry_date) VALUES(?,?,?,?,?,?)")) {
                        p.setInt(1, purchaseId); p.setInt(2, line.medicineId()); p.setString(3, line.batchNumber().trim());
                        p.setInt(4, line.quantity()); p.setDouble(5, line.unitCost()); p.setString(6, line.expiryDate()); p.executeUpdate();
                    }
                    try (PreparedStatement p = c.prepareStatement("INSERT INTO batches(medicine_id,batch_number,quantity,expiry_date,purchase_price) VALUES(?,?,?,?,?)")) {
                        p.setInt(1, line.medicineId()); p.setString(2, line.batchNumber().trim()); p.setInt(3, line.quantity());
                        p.setString(4, line.expiryDate()); p.setDouble(5, line.unitCost()); p.executeUpdate();
                    }
                }
                c.commit();
                return ResponseEntity.status(201).body(Map.of("purchaseId", purchaseId, "totalCost", total, "message", "Purchase recorded and stock updated."));
            } catch (Exception e) {
                c.rollback();
                if (e instanceof IllegalArgumentException) return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
                if (e instanceof SQLException se) throw se;
                throw new SQLException(e);
            } finally { c.setAutoCommit(true); }
        }
    }

    @PostMapping("/sales")
    public ResponseEntity<?> sell(@RequestBody SaleInput x) throws SQLException {
        if(x.items()==null || x.items().isEmpty()) return ResponseEntity.badRequest().body(Map.of("error","A sale must contain at least one item."));
        try(Connection c=db.connection()) {
            c.setAutoCommit(false);
            try {
                Map<Integer,Integer> combined = new LinkedHashMap<>();
                for (SaleLine item : x.items()) combined.merge(item.medicineId(), item.quantity(), Integer::sum);
                List<SaleLine> saleLines = combined.entrySet().stream().map(e -> new SaleLine(e.getKey(), e.getValue())).toList();
                double total=0;
                for(SaleLine line:saleLines) {
                    if(line.quantity()<=0) throw new IllegalArgumentException("Sale quantity must be positive.");
                    try(PreparedStatement p=c.prepareStatement("SELECT COALESCE(SUM(quantity),0) FROM batches WHERE medicine_id=? AND expiry_date>=?")) {
                        p.setInt(1,line.medicineId()); p.setString(2,LocalDate.now().toString());
                        try(ResultSet r=p.executeQuery()){ if(!r.next() || r.getInt(1)<line.quantity()) throw new IllegalArgumentException("Insufficient stock for medicine ID "+line.medicineId()); }
                    }
                    try(PreparedStatement p=c.prepareStatement("SELECT unit_price FROM medicines WHERE id=?")) {
                        p.setInt(1,line.medicineId()); try(ResultSet r=p.executeQuery()){if(!r.next()) throw new IllegalArgumentException("Medicine not found."); total+=r.getDouble(1)*line.quantity();}
                    }
                }
                int saleId;
                try(PreparedStatement p=c.prepareStatement("INSERT INTO sales(total_amount,payment_method) VALUES(?,?)",Statement.RETURN_GENERATED_KEYS)) {
                    p.setDouble(1,total); p.setString(2,blankToDefault(x.paymentMethod(),"CASH")); p.executeUpdate();
                    try(ResultSet k=p.getGeneratedKeys()){k.next();saleId=k.getInt(1);}
                }
                for(SaleLine line:saleLines) {
                    double price;
                    try(PreparedStatement p=c.prepareStatement("SELECT unit_price FROM medicines WHERE id=?")){p.setInt(1,line.medicineId());try(ResultSet r=p.executeQuery()){r.next();price=r.getDouble(1);}}
                    try(PreparedStatement p=c.prepareStatement("INSERT INTO sale_items(sale_id,medicine_id,quantity,unit_price,line_total) VALUES(?,?,?,?,?)")){
                        p.setInt(1,saleId);p.setInt(2,line.medicineId());p.setInt(3,line.quantity());p.setDouble(4,price);p.setDouble(5,price*line.quantity());p.executeUpdate();
                    }
                    int remaining=line.quantity();
                    try(PreparedStatement p=c.prepareStatement("SELECT id,quantity FROM batches WHERE medicine_id=? AND expiry_date>=? AND quantity>0 ORDER BY expiry_date,id")){
                        p.setInt(1,line.medicineId());p.setString(2,LocalDate.now().toString());
                        try(ResultSet r=p.executeQuery()){
                            while(r.next() && remaining>0){int take=Math.min(remaining,r.getInt("quantity"));
                                try(PreparedStatement u=c.prepareStatement("UPDATE batches SET quantity=quantity-? WHERE id=?")){u.setInt(1,take);u.setInt(2,r.getInt("id"));u.executeUpdate();}
                                remaining-=take;
                            }
                        }
                    }
                }
                c.commit(); return ResponseEntity.status(201).body(Map.of("saleId",saleId,"totalAmount",total,"message","Sale completed and stock deducted."));
            } catch(Exception e){c.rollback(); if(e instanceof IllegalArgumentException) return ResponseEntity.badRequest().body(Map.of("error",e.getMessage())); if(e instanceof SQLException se) throw se; throw new SQLException(e);}
            finally {c.setAutoCommit(true);}
        }
    }



    @GetMapping("/batches")
    public List<Map<String,Object>> batches() throws SQLException {
        List<Map<String,Object>> out=new ArrayList<>();
        String q="SELECT m.name medicine_name,b.batch_number,b.quantity,b.expiry_date,b.purchase_price FROM batches b JOIN medicines m ON m.id=b.medicine_id ORDER BY b.expiry_date,b.id";
        try(Connection c=db.connection();Statement st=c.createStatement();ResultSet r=st.executeQuery(q)){
            while(r.next()) out.add(Map.of("medicineName",r.getString("medicine_name"),"batchNumber",r.getString("batch_number"),"quantity",r.getInt("quantity"),"expiryDate",r.getString("expiry_date"),"purchasePrice",r.getDouble("purchase_price")));
        } return out;
    }

    @GetMapping("/employees")
    public List<Map<String,Object>> employees() throws SQLException {
        List<Map<String,Object>> out = new ArrayList<>();
        try (Connection c=db.connection(); Statement st=c.createStatement(); ResultSet r=st.executeQuery("SELECT id,full_name,username,role FROM employees ORDER BY full_name")) {
            while(r.next()) out.add(Map.of("id",r.getInt("id"),"fullName",r.getString("full_name"),"username",r.getString("username"),"role",r.getString("role")));
        }
        return out;
    }

    @PostMapping("/employees")
    public ResponseEntity<?> createEmployee(@RequestBody EmployeeInput x) throws SQLException {
        if (x.fullName()==null || x.fullName().isBlank() || x.username()==null || x.username().isBlank() || x.password()==null || x.password().length()<6)
            return ResponseEntity.badRequest().body(Map.of("error","Full name, username and a password of at least 6 characters are required."));
        String role = normalizeRole(x.role());
        if (role == null || "ADMIN".equals(role)) return ResponseEntity.badRequest().body(Map.of("error","New employee role must be PHARMACIST or CASHIER. ADMIN role can only be assigned by the administrator."));
        try(Connection c=db.connection(); PreparedStatement p=c.prepareStatement("INSERT INTO employees(full_name,username,password,role) VALUES(?,?,?,?)",Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1,x.fullName().trim()); p.setString(2,x.username().trim()); p.setString(3,hashPassword(x.password())); p.setString(4,role); p.executeUpdate();
            try(ResultSet k=p.getGeneratedKeys()){return ResponseEntity.status(201).body(Map.of("id",k.next()?k.getInt(1):0,"message","Employee account created."));}
        } catch(SQLException e) { return ResponseEntity.status(409).body(Map.of("error","Username already exists.")); }
    }

    @PutMapping("/employees/{id}/role")
    public ResponseEntity<?> assignEmployeeRole(@PathVariable int id, @RequestBody RoleInput x) throws SQLException {
        String role=normalizeRole(x.role());
        if(role==null) return ResponseEntity.badRequest().body(Map.of("error","Role must be ADMIN, PHARMACIST or CASHIER."));
        try(Connection c=db.connection(); PreparedStatement p=c.prepareStatement("UPDATE employees SET role=? WHERE id=?")) {
            p.setString(1,role); p.setInt(2,id);
            return p.executeUpdate()==0?ResponseEntity.notFound().build():ResponseEntity.ok(Map.of("message","Employee role updated."));
        }
    }


    private String hashPassword(String raw) {
        try {
            byte[] salt = new byte[16]; new java.security.SecureRandom().nextBytes(salt);
            javax.crypto.SecretKeyFactory f = javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            javax.crypto.spec.PBEKeySpec spec = new javax.crypto.spec.PBEKeySpec(raw.toCharArray(), salt, 120000, 256);
            byte[] hash = f.generateSecret(spec).getEncoded(); spec.clearPassword();
            return "PBKDF2$120000$" + Base64.getEncoder().encodeToString(salt) + "$" + Base64.getEncoder().encodeToString(hash);
        } catch (java.security.GeneralSecurityException e) { throw new IllegalStateException("Password hashing failed.", e); }
    }

    private String normalizeRole(String role) {
        if(role==null) return null;
        String v=role.trim().toUpperCase(Locale.ROOT);
        return Set.of("ADMIN","PHARMACIST","CASHIER").contains(v)?v:null;
    }

    @GetMapping("/dashboard")
    public Map<String,Object> dashboard() throws SQLException {
        try(Connection c=db.connection(); Statement s=c.createStatement()) {
            int medicineCount=scalar(s,"SELECT COUNT(*) FROM medicines");
            int supplierCount=scalar(s,"SELECT COUNT(*) FROM suppliers");
            int stock=scalar(s,"SELECT COALESCE(SUM(quantity),0) FROM batches");
            int low=scalar(s,"SELECT COUNT(*) FROM (SELECT medicine_id,SUM(quantity) q FROM batches GROUP BY medicine_id HAVING q<10)");
            return Map.of("medicineCount",medicineCount,"supplierCount",supplierCount,"totalUnitsInStock",stock,"lowStockMedicineCount",low);
        }
    }
    private int scalar(Statement s,String q)throws SQLException{try(ResultSet r=s.executeQuery(q)){return r.next()?r.getInt(1):0;}}
    private String blankToNull(String s){return s==null||s.isBlank()?null:s.trim();}
    private String blankToDefault(String s,String d){return s==null||s.isBlank()?d:s.trim();}
    public record LoginInput(String username,String password){}
    public record EmployeeInput(String fullName,String username,String password,String role){}
    public record RoleInput(String role,String adminUsername,String adminPassword){}
    public record MedicineInput(String name,String barcode,double unitPrice,boolean prescriptionRequired){}
    public record SupplierInput(String name,String phone,String address){}
    public record BatchInput(int medicineId,String batchNumber,int quantity,String expiryDate,double purchasePrice){}
    public record PurchaseLine(int medicineId,int quantity,double unitCost,String batchNumber,String expiryDate){}
    public record PurchaseInput(int supplierId,String purchaseDate,List<PurchaseLine> items){}
    public record SaleLine(int medicineId,int quantity){}
    public record SaleInput(List<SaleLine> items,String paymentMethod){}
    @GetMapping("/reports/expiration")
    public List<Map<String,Object>> expirationReport() throws SQLException {
        List<Map<String,Object>> out = new ArrayList<>();
        String q = """
            SELECT m.name medicineName, b.batch_number batchNumber,
                   b.quantity quantity, b.expiry_date expiryDate,
                   CASE
                     WHEN b.expiry_date < date('now') THEN 'EXPIRED'
                     WHEN b.expiry_date <= date('now','+30 days') THEN 'EXPIRING SOON'
                     ELSE 'VALID'
                   END status
            FROM batches b
            JOIN medicines m ON m.id=b.medicine_id
            WHERE b.quantity > 0
              AND b.expiry_date <= date('now','+30 days')
            ORDER BY b.expiry_date
            """;
        try (Connection c=db.connection();
             PreparedStatement p=c.prepareStatement(q);
             ResultSet r=p.executeQuery()) {
            while(r.next()) {
                Map<String,Object> item = new LinkedHashMap<>();
                item.put("medicineName",r.getString("medicineName"));
                item.put("batchNumber",r.getString("batchNumber"));
                item.put("quantity",r.getInt("quantity"));
                item.put("expiryDate",r.getString("expiryDate"));
                item.put("status",r.getString("status"));
                out.add(item);
            }
        }
        return out;
    }

    @GetMapping("/reports/inventory")
    public List<Map<String,Object>> inventoryReport() throws SQLException {
        List<Map<String,Object>> out = new ArrayList<>();
        String q = """
            SELECT m.name medicineName, m.barcode barcode,
                   COALESCE(SUM(CASE WHEN b.expiry_date >= date('now')
                                     THEN b.quantity ELSE 0 END),0) availableStock
            FROM medicines m
            LEFT JOIN batches b ON b.medicine_id=m.id
            GROUP BY m.id
            ORDER BY m.name
            """;
        try (Connection c=db.connection();
             PreparedStatement p=c.prepareStatement(q);
             ResultSet r=p.executeQuery()) {
            while(r.next()) {
                Map<String,Object> item = new LinkedHashMap<>();
                item.put("medicineName",r.getString("medicineName"));
                item.put("barcode",Objects.toString(r.getString("barcode"),""));
                item.put("availableStock",r.getInt("availableStock"));
                item.put("outOfStock",r.getInt("availableStock")==0);
                out.add(item);
            }
        }
        return out;
    }

    @GetMapping("/reports/purchases")
    public List<Map<String,Object>> purchaseReport() throws SQLException {
        List<Map<String,Object>> out = new ArrayList<>();
        String q = """
            SELECT p.id purchaseId, p.purchase_date purchaseDate,
                   s.name supplierName, p.total_cost totalCost,
                   GROUP_CONCAT(m.name || ' (' || pi.quantity || ')', ', ') items
            FROM purchases p
            JOIN suppliers s ON s.id=p.supplier_id
            LEFT JOIN purchase_items pi ON pi.purchase_id=p.id
            LEFT JOIN medicines m ON m.id=pi.medicine_id
            GROUP BY p.id
            ORDER BY p.purchase_date DESC, p.id DESC
            """;
        try (Connection c=db.connection();
             PreparedStatement p=c.prepareStatement(q);
             ResultSet r=p.executeQuery()) {
            while(r.next()) {
                Map<String,Object> item = new LinkedHashMap<>();
                item.put("purchaseId",r.getInt("purchaseId"));
                item.put("purchaseDate",r.getString("purchaseDate"));
                item.put("supplierName",r.getString("supplierName"));
                item.put("items",Objects.toString(r.getString("items"),""));
                item.put("totalCost",r.getDouble("totalCost"));
                out.add(item);
            }
        }
        return out;
    }
}
