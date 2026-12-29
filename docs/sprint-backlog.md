# Sprint 1 Backlog — Assignment 3

Sprint Goal: Deliver a demonstrable first increment for one pharmacy covering employee administration, medicines, suppliers, batch inventory, purchases, sales and stock updates.

Story point estimates below are added for Assignment 3; Assignment 2 did not specify estimates. All 52 tasks are assigned to the sole student developer, Taha Öztürk.

| # | User story | SP | Acceptance criteria |
|---:|---|---:|---|
| 1 | Create Employee Account | 3 | A valid full name, unique username and password of at least six characters create an employee record; duplicate usernames and invalid fields are rejected. |
| 2 | Assign Employee Role | 3 | Only authenticated ADMIN users can create employee accounts and assign ADMIN, PHARMACIST or CASHIER roles. Successful login establishes a session token; protected operations enforce role-specific permissions on the server. |
| 3 | Add New Medicine | 3 | A medicine with a name and non-negative selling price can be saved; an optional barcode must be unique; the saved medicine appears in the catalogue. |
| 4 | Update Medicine Information | 2 | An existing medicine can have its name, barcode, selling price and prescription-required flag updated; an unknown medicine ID returns not-found. |
| 5 | View Current Stock | 2 | The catalogue displays each medicine and its aggregate quantity calculated from recorded batches. |
| 6 | Manage Medicine Batches | 5 | A batch is linked to an existing medicine and requires a unique medicine/batch number, positive quantity, non-negative purchase cost and future expiry date. |
| 7 | Register Supplier | 2 | A supplier with a name can be saved; phone and address are optional; the saved supplier is available for purchase entry. |
| 8 | Record Purchase | 5 | A purchase references an existing supplier and at least one purchase line; valid purchase data is saved atomically. |
| 9 | Record Sales Transaction | 5 | A sale contains at least one valid sale line and payment method; the sale is rejected if medicine or quantity is invalid or stock is insufficient. |
| 10 | Manage Purchase Items | 3 | One purchase accepts multiple medicine lines, each with quantity, unit cost, batch number and expiry date. |
| 11 | Update Stock After Purchase | 3 | Each valid purchase line creates a corresponding batch and increases the relevant medicine stock as part of the purchase transaction. |
| 12 | Manage Sale Items | 3 | One sale accepts multiple medicine lines and records each line quantity, unit price and line total. |
| 13 | Update Stock After Sale | 5 | Available stock is checked before commit; quantities are deducted from eligible batches in earliest-expiry order; insufficient stock causes rejection without partial deduction. |

## Task allocation
### Create Employee Account (3 SP)
- Design the employee account form. — **Taha Öztürk**
- Define employee information fields. — **Taha Öztürk**
- Implement employee account creation. — **Taha Öztürk**
- Test employee account creation. — **Taha Öztürk**
### Assign Employee Role (3 SP)
- Define employee roles and permissions. — **Taha Öztürk**
- Design the role assignment interface. — **Taha Öztürk**
- Implement employee role assignment. — **Taha Öztürk**
- Test role-based access permissions. — **Taha Öztürk**
### Add New Medicine (3 SP)
- Define medicine information fields. — **Taha Öztürk**
- Design the medicine registration form. — **Taha Öztürk**
- Implement medicine registration functionality. — **Taha Öztürk**
- Test medicine registration. — **Taha Öztürk**
### Update Medicine Information (2 SP)
- Identify medicine fields that can be updated. — **Taha Öztürk**
- Design the medicine update interface. — **Taha Öztürk**
- Implement medicine information update functionality. — **Taha Öztürk**
- Test medicine information updates. — **Taha Öztürk**
### View Current Stock (2 SP)
- Define stock information requirements. — **Taha Öztürk**
- Design the current stock display interface. — **Taha Öztürk**
- Implement current stock viewing functionality. — **Taha Öztürk**
- Test stock quantity display. — **Taha Öztürk**
### Manage Medicine Batches (5 SP)
- Define medicine batch information fields. — **Taha Öztürk**
- Design the batch registration interface. — **Taha Öztürk**
- Implement medicine batch recording functionality. — **Taha Öztürk**
- Test batch quantity and expiration date tracking. — **Taha Öztürk**
### Register Supplier (2 SP)
- Define supplier information fields. — **Taha Öztürk**
- Design the supplier registration form. — **Taha Öztürk**
- Implement supplier registration functionality. — **Taha Öztürk**
- Test supplier registration. — **Taha Öztürk**
### Record Purchase (5 SP)
- Define purchase information fields. — **Taha Öztürk**
- Design the purchase recording interface. — **Taha Öztürk**
- Implement purchase recording functionality. — **Taha Öztürk**
- Test purchase record creation. — **Taha Öztürk**
### Record Sales Transaction (5 SP)
- Define sales transaction information fields. — **Taha Öztürk**
- Design the sales recording interface. — **Taha Öztürk**
- Implement sales transaction recording functionality. — **Taha Öztürk**
- Test sales transaction creation. — **Taha Öztürk**
### Manage Purchase Items (3 SP)
- Define purchase item information fields. — **Taha Öztürk**
- Design the purchase item entry interface. — **Taha Öztürk**
- Implement adding medicine items to purchases. — **Taha Öztürk**
- Test purchase item quantities and unit costs. — **Taha Öztürk**
### Update Stock After Purchase (3 SP)
- Define stock update rules for received purchases. — **Taha Öztürk**
- Connect purchase items with medicine batches. — **Taha Öztürk**
- Implement stock quantity updates after purchase. — **Taha Öztürk**
- Test stock updates after receiving medicines. — **Taha Öztürk**
### Manage Sale Items (3 SP)
- Define sale item information fields. — **Taha Öztürk**
- Design the sale item entry interface. — **Taha Öztürk**
- Implement adding medicines to sales. — **Taha Öztürk**
- Test sale item quantities and prices. — **Taha Öztürk**
### Update Stock After Sale (5 SP)
- Define stock deduction rules for sales. — **Taha Öztürk**
- Check available stock before completing a sale. — **Taha Öztürk**
- Implement stock quantity updates after sales. — **Taha Öztürk**
- Test stock deduction and quantity validation. — **Taha Öztürk**