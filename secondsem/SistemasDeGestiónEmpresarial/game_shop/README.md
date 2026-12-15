# Game Shop (`game_shop`) — Complete Exam Guide & Cheat Sheet

This guide explains every file, class, method, XML view, security rule, and exam modification recipe for the **`game_shop`** Odoo module.

---

## 1. Module Architecture & Load Order

```text
game_shop/
├── __init__.py                 # Imports models/
├── __manifest__.py             # Metadata, dependencies, and exact XML/CSV load order
├── models/
│   ├── __init__.py             # Imports all 5 Python model files
│   ├── product_template.py     # Extends product.template (game_kind, pegi_age, packs)
│   ├── game_order.py           # Main reservation model (game.order) + state workflow + quotation creation
│   ├── game_order_line.py      # Reservation lines (game.order.line) + subtotal calculation
│   ├── res_partner.py          # Extends res.partner with customer reservation history
│   └── sale_order.py           # Extends sale.order with origin reservation link
├── security/
│   ├── security.xml            # Category, Employee/Manager groups, and Record Rules
│   └── ir.model.access.csv     # Model-level CRUD permissions per group
├── views/
│   ├── game_order_views.xml    # List, Form, Search views & Window Action for game.order
│   ├── product_template_views.xml # Product form tab + Catalog & Packs actions
│   ├── res_partner_views.xml   # Customer form tab with reservation history
│   ├── sale_order_views.xml    # Quotation form field linking back to game.order
│   └── menu_views.xml          # Top-level app menu & submenus
└── data/
    └── game_data.xml           # Starter consoles, games, accessories, and 1 pack
```

### Why the `__manifest__.py` order matters
Odoo loads files strictly from top to bottom during installation/upgrade:
1. **`security/security.xml` first:** Defines `group_game_employee` and `group_game_manager`.
2. **`security/ir.model.access.csv` second:** References those group XML IDs (`group_game_employee`, `group_game_manager`). If loaded before `security.xml`, Odoo throws `External ID not found`.
3. **Views before `menu_views.xml`:** `menu_views.xml` references actions (`action_game_order`, `action_game_catalog`, `action_game_packs`) defined inside the view files.
4. **`data/game_data.xml` last:** Inserts records into `product.template` after all fields and constraints exist.

---

## 2. Line-by-Line Model Explanations (`models/`)

### 2.1 `models/product_template.py` (Catalog & Packs)
* **`_inherit = "product.template"`**: Adds columns directly to Odoo's existing product table rather than creating a new table.
* **`game_kind`**: `Selection` field distinguishing `'game'`, `'console'`, `'accessory'`, and `'pack'`. Default `'game'`, `required=True`.
* **`pegi_age`**: `Integer` storing minimum age rating (default `3`).
* **`pack_console_id`, `pack_game_id`, `pack_accessory_id`**: `Many2one` self-references to `product.template` with `domain` filters so the dropdowns in the UI only show valid items of that type.
* **`pack_savings` (`@api.depends` + `store=True`)**:
  * Triggers automatically whenever `game_kind`, `list_price`, or any of the 3 component prices change.
  * Formula: `(console + game + accessory) - pack.list_price`.
  * `store=True` saves the value in PostgreSQL so it can be searched, grouped, and summed in list views.
* **`_onchange_game_kind` (`@api.onchange`)**: UX helper in the form view. If you switch a product away from `'pack'`, it wipes the three component fields immediately on screen before saving.
* **`_check_pegi_age` & `_check_pack_components` (`@api.constrains`)**:
  * **Server-side database protection** (runs on `create` and `write`, even via XML data or RPC).
  * Rejects negative `pegi_age`.
  * Enforces that a `'pack'` has all 3 components set AND each component matches its required `game_kind`, while non-packs cannot have components attached.

### 2.2 `models/game_order.py` (Reservations & Quotation Bridge)
* **`_name = "game.order"`**: Creates a new PostgreSQL table `game_order`.
* **`_order = "order_date desc, id desc"`**: Sorts newest reservations first in list views.
* **`line_ids`**: `One2many` pointing to `game.order.line` via its inverse `Many2one` field `'order_id'`.
* **`amount_total`**: Computed and stored sum of `line_ids.subtotal` using `sum(order.line_ids.mapped("subtotal"))`.
* **`_check_lines_and_state` (`@api.constrains`)**: Prevents moving into `'reserved'`, `'ready'`, or `'delivered'` if `line_ids` is empty.
* **Workflow buttons (`action_reserve`, `action_ready`, `action_deliver`, `action_cancel`)**:
  * Each method loops `for order in self:` (crucial in Odoo so methods work on recordsets, not just single records).
  * Validates the current `state` before transitioning and raises `UserError` / `ValidationError` on invalid transitions (e.g., cancelling an already delivered order).
* **`action_create_quotation()`**:
  1. `self.ensure_one()`: Ensures the button is run on a single reservation record.
  2. Guards against duplicates (`if self.sale_order_id: raise UserError(...)`) and empty orders (`if not self.line_ids:`).
  3. **Variant translation (`line.product_id.product_variant_id`)**: `game.order.line` links to `product.template`, whereas `sale.order.line` requires `product.product` (the concrete variant). Accessing `.product_variant_id` bridges the two models cleanly.
  4. **Command tuple `(0, 0, {...})`**: Standard Odoo ORM syntax to create new child `sale.order.line` records inline during `sale.order.create()`.
  5. Links `self.sale_order_id = sale_order.id` and returns an `ir.actions.act_window` dictionary so Odoo opens the newly generated quotation form immediately.

### 2.3 `models/game_order_line.py` (Reservation Lines)
* **`order_id`**: `Many2one("game.order", required=True, ondelete="cascade")`. `ondelete="cascade"` means deleting a reservation automatically deletes its lines.
* **`subtotal`**: Computed and stored (`quantity * price_unit`).
* **`_onchange_product_id`**: Auto-fills `price_unit` from `product_id.list_price` when selecting a product in the editable list, while still allowing manual price overrides.
* **`_check_quantity_and_price`**: Enforces `quantity > 0` and `price_unit >= 0`.

### 2.4 `models/res_partner.py` & `models/sale_order.py`
* **`res.partner`**: Adds `game_order_ids` (`One2many`) and a non-stored computed `game_order_count` (`len(partner.game_order_ids)`).
* **`sale.order`**: Adds `game_order_id` (`Many2one` with `ondelete="restrict"`), preventing deletion of a `game.order` if a linked quotation still exists.

---

## 3. Security Explained (`security/`)

### 3.1 `security.xml`
* **`ir.module.category`**: Creates the "Game Shop" dropdown section in *Settings -> Users*.
* **`group_game_employee`**: Inherits `base.group_user` (Internal User).
* **`group_game_manager`**: Uses `implied_ids` referencing `group_game_employee`, meaning Managers automatically inherit all Employee permissions plus their own.
* **Record Rules (`ir.rule`)**:
  * `rule_game_order_employee_own`: Filters `game.order` with `[('create_uid', '=', user.id)]` so employees only see and edit reservations they created.
  * `rule_game_order_manager_all`: Uses `[(1, '=', 1)]` (always true) so managers see every reservation in the system.

### 3.2 `ir.model.access.csv`
Controls table-level CRUD (`perm_read`, `perm_write`, `perm_create`, `perm_unlink`):
* Note the naming rule: model `game.order` becomes `model_game_order` (dots replaced by underscores).
* Employees get `1,1,1,0` (cannot delete records); Managers get `1,1,1,1` (full CRUD).

---

## 4. Views, XPaths & Actions Explained (`views/`)

* **Odoo 18 `<list>` tag**: Odoo 18 uses `<list>` instead of `<tree>`. (If your classroom server runs Odoo 17 or older, replace `<list>` with `<tree>` and `view_mode="tree,form"`).
* **Dynamic visibility (`invisible="..."`)**: In Odoo 17/18, XML uses Python-like expressions directly (`invisible="state != 'draft'"`) instead of the old `attrs` dictionary.
* **Editable inline lines**: `<list editable="bottom">` inside `game_order_views.xml` lets users add products directly inside the reservation form without opening a popup modal.
* **XPath Inheritance**:
  * `product_template_views.xml`: `<xpath expr="//notebook" position="inside">` appends a new `<page string="Game Shop">` tab to the standard product form.
  * `res_partner_views.xml`: Appends a `"Reservas Game Shop"` tab to the customer form.
  * `sale_order_views.xml`: `<xpath expr="//field[@name='partner_id']" position="after">` places `game_order_id` right below the customer field on quotations.
* **Filtered Menu Action (`action_game_packs`)**: Uses `<field name="domain">[('game_kind', '=', 'pack')]</field>` to show only packs, and `<field name="context">{'default_game_kind': 'pack'}</field>` so clicking "New" inside the Packs menu pre-selects `'pack'`.

---

## 5. Exam Cheat Sheet: "If the Teacher Asks You To..."

### Recipe 1: Add a new field (e.g., `notes` or `discount` on `game.order`)
1. **Python (`models/game_order.py`)**: Add `notes = fields.Text(string="Notas")` inside `GameOrder`.
2. **XML (`views/game_order_views.xml`)**: Add `<field name="notes"/>` inside `<sheet>` in `view_game_order_form`.
3. **Upgrade module**: Restart Odoo or run `-u game_shop`.

### Recipe 2: Add a new state & workflow button (e.g., `'paid'` / "Pagado")
1. **Python (`models/game_order.py`)**:
   * Add `("paid", "Pagado")` to `state = fields.Selection(...)`.
   * Add button method:
     ```python
     def action_pay(self):
         for order in self:
             if order.state != "reserved":
                 raise UserError("Solo se pueden pagar reservas confirmadas.")
             order.state = "paid"
     ```
2. **XML (`views/game_order_views.xml`)**:
   * Add `<button name="action_pay" string="Marcar Pagado" type="object" class="oe_highlight" invisible="state != 'reserved'"/>` inside `<header>`.
   * Add `paid` to `statusbar_visible="draft,reserved,paid,ready,delivered"`.

### Recipe 3: Add a new validation rule (`@api.constrains`)
1. **Python**: Decorate a method with `@api.constrains("field_name")`, loop `for rec in self:`, check the invalid condition, and `raise ValidationError("Mensaje claro")`.
2. **Remember**: Import `from odoo.exceptions import ValidationError` at the top of the file.

### Recipe 4: Change a computed field formula
1. **Python**: Edit the method named in `compute="_compute_..."` AND make sure every field read inside the formula is listed inside `@api.depends(...)`.
2. **If `store=True`**: Changing the formula in Python does not recalculate existing database rows until those dependent fields are edited or recomputed.

### Recipe 5: Add a Search Filter or Group By
1. **XML (`views/game_order_views.xml`)**: Inside `<search>`:
   * Filter: `<filter string="Cancelados" name="cancelled" domain="[('state', '=', 'cancelled')]"/>`
   * Group By: `<filter string="Fecha" name="group_date" context="{'group_by': 'order_date'}"/>`

### Recipe 6: Add a new Security Group or change Record Rule
1. **Group (`security/security.xml`)**: Create a `<record id="group_..." model="res.groups">` with `category_id` and `implied_ids`.
2. **CSV (`security/ir.model.access.csv`)**: Add a row with unique `id`, `name`, `model_id/id` (`model_game_order`), `group_id/id` (`group_...`), and `1`/`0` permissions.
3. **Rule (`security/security.xml`)**: Edit `<field name="domain_force">` (e.g., `[('platform', '=', 'ps5')]`).

### Recipe 7: Add a Server Action (Bulk action in "Action" menu)
In `views/game_order_views.xml`:
```xml
<record id="action_server_mark_ready" model="ir.actions.server">
    <field name="name">Marcar como listos</field>
    <field name="model_id" ref="model_game_order"/>
    <field name="binding_model_id" ref="model_game_order"/>
    <field name="binding_view_types">list</field>
    <field name="state">code</field>
    <field name="code">records.action_ready()</field>
</record>
```

---

## 6. Fast Debugging Checklist (Common Exam Errors)

| Error Message | Cause | Fix |
| :--- | :--- | :--- |
| `External ID not found: game_shop.xxx` | XML/CSV references an ID before it is loaded, or a typo in `ref="..."`. | Check load order in `__manifest__.py` and verify exact spelling of the ID. |
| `Field 'xyz' does not exist` | XML view uses a field name not defined on the Python model (or forgot to restart Odoo). | Check spelling in Python `models/*.py` and restart Odoo server + upgrade module (`-u game_shop`). |
| `Invalid field ... in leaf` | Typo in a `domain="[('field', '=', ...)]"` or `domain_force`. | Verify the exact field name on that target model. |
| `AccessError` when testing as Employee | Missing line in `ir.model.access.csv` or `record rule` blocks access. | Verify `model_<model_name>` and `group_<group_name>` in `ir.model.access.csv`. |
| `Element '<xpath expr="...">' cannot be located` | Inherited view XPath doesn't match parent view structure. | Enable Developer Mode -> *Edit View: Form* -> *Inherited Views* / *View Architecture* to inspect exact tags. |
