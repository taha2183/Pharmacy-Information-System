# Sprint 1 implementation status

The integrated application includes employee account creation, role assignment, login/logout, and server-side role-based authorization. Roles are ADMIN, PHARMACIST, and CASHIER. ADMIN manages employee accounts and roles and has full access. PHARMACIST manages medicines, suppliers, batches, purchases, and sales. CASHIER can view the medicine catalogue and record sales only. Unauthorized API requests are rejected with HTTP 401 (unauthenticated) or HTTP 403 (insufficient role).

Other implemented workflows include medicine create/update/current stock, supplier registration, batch receiving, multi-item purchases with stock increases, multi-item sales with stock deductions, insufficient-stock validation, and FEFO batch deduction.

Before submission, run `mvn clean test` and perform the manual acceptance checks in README.md on the target Windows computer. The source-generation environment used for this package did not have Maven installed, so a local Maven build result is not claimed here.
