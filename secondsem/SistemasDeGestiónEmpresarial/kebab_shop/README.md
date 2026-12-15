# Kebab Shop (`kebab_shop`) — Odoo 18 module

Solution to the "Encargo Kebab Shop" review project, with an explanation of everything and a
section for **"if the teacher asks me to change X, what do I do?"**.

> **Honest note.** The Python syntax, the XML well-formedness, the CSV and the manifest were checked.
> I could **not** run it inside a real Odoo 18. The riskiest parts are the XPaths (section 5). Install it,
> and if something fails, the error message tells you the file and the line. Section 10 lists the most likely errors.

---

## 1. The big picture (read this first)

An Odoo module is a folder with **4 kinds of things**. Each requirement of the client lands in one of them:

| Kind | Folder | What it answers | Example in this project |
|---|---|---|---|
| **Models** (Python) | `models/` | What data exists and what rules apply | `kebab.order`, the computed total, the state buttons |
| **Views / actions / menus** (XML) | `views/` | What the user sees and where | the form with the statusbar, the menu "Carta → Menús" |
| **Security** | `security/` | Who can do what | groups, `ir.model.access.csv`, `ir.rule` |
| **Data** | `data/`, `demo/` | Records loaded at install | the 6 products; the demo orders |

And the file that ties it all together: **`__manifest__.py`** (name, dependencies, **list of files in load order**).

```
kebab_shop/
├── __init__.py            -> from . import models
├── __manifest__.py        -> depends + data (ORDER matters) + demo
├── models/
│   ├── __init__.py        -> imports every model file
│   ├── product_template.py  (inherits product.template: kind, components, savings)
│   ├── kebab_order.py       (NEW model: the order, states, quotation button)
│   ├── kebab_order_line.py  (NEW model: order lines)
│   ├── res_partner.py       (inherits res.partner: kebab_order_ids)
│   └── sale_order.py        (inherits sale.order: kebab_order_id)
├── security/
│   ├── security.xml         (groups + record rules)
│   └── ir.model.access.csv  (CRUD permissions per model and group)
├── views/
│   ├── product_template_views.xml
│   ├── kebab_order_views.xml
│   ├── sale_order_views.xml
│   ├── res_partner_views.xml
│   └── menus.xml
├── data/kebab_data.xml      (the 6 products, loaded always)
└── demo/kebab_demo.xml      (1 contact + 2 orders, only with demo data)
```

**Two key words you must know:**
- `_name = 'x'` **creates a new model** (new table). Used in `kebab.order` and `kebab.order.line`.
- `_inherit = 'x'` **extends an existing model** (adds fields/methods to it). Used in `product.template`, `res.partner`, `sale.order`.

---

## 2. The manifest

```python
'depends': ['base', 'product', 'sale'],
'data': [
    'security/security.xml',            # 1. groups (other files refer to them)
    'security/ir.model.access.csv',     # 2. access rights (refer to the models and groups)
    'views/product_template_views.xml', # 3. views and actions...
    'views/kebab_order_views.xml',
    'views/sale_order_views.xml',
    'views/res_partner_views.xml',
    'views/menus.xml',                  # 4. menus LAST (they refer to actions)
    'data/kebab_data.xml',              # 5. initial data
],
'demo': ['demo/kebab_demo.xml'],
```

**Why the order?** Odoo loads the files in this order. If a file uses an XML ID (`ref="..."`) that is
defined in a file loaded **later**, the install fails with `External ID not found`.
Rule: *whoever defines goes before whoever uses.*

- `depends`: modules that must be installed first. `sale` brings `product` and `sales_team` (the Sales groups).
- `data`: always loaded. `demo`: only in databases with demo data.
- `'application': True` makes it appear as an app.

---

## 3. Models explained

### 3.1 `product_template.py` — the menu card (`_inherit = 'product.template'`)

The client wants **no new product model**, so we extend the standard one.

| Field | Meaning |
|---|---|
| `kebab_kind` | Selection main/side/drink/menu. **No default** → foreign products stay empty |
| `kebab_main_id`, `kebab_side_id`, `kebab_drink_id` | Many2one to `product.template` with a **domain** (active + sellable + right kind) |
| `kebab_savings` | Computed Float, **not stored**: components − menu price |

**The compute** (`_compute_kebab_savings`):
```python
@api.depends('kebab_kind', 'list_price',
             'kebab_main_id.list_price', 'kebab_side_id.list_price', 'kebab_drink_id.list_price')
```
`@api.depends` lists what the result depends on. Odoo recomputes when **any** of them changes.
That's why the savings update when you change the menu price or a component price.
Test: 5.50 + 2.00 + 1.50 − 8.00 = **1.00**; with potatoes at 2.50 → **1.50**.
Not a complete menu → `0.0`. It can be negative (menu more expensive than the parts).

**Three protections (domain ≠ security):**
1. **Domain** on the field → only helps the dropdown. A user can still bypass it (RPC, import).
2. **`@api.constrains` `_check_kebab_menu_components`** → runs on save, in Python. Rejects a menu with a missing component or a component of the wrong kind with `ValidationError`. *This is "check it also in Python, not only in the domain".*
3. **`_check_kebab_price`** → negative price is rejected **only if `kebab_kind` is set**, so foreign products behave as standard.

**The onchange:**
```python
@api.onchange('kebab_kind')
def _onchange_kebab_kind(self):
    if self.kebab_kind != 'menu':
        self.kebab_main_id = False ...
```
`onchange` runs **in the form, before saving**, only when the user changes that field. It is for convenience.
It does not protect data (the constraint does).

### 3.2 `kebab_order.py` — the order (`_name = 'kebab.order'`)

- `_order = 'pickup_at asc, id asc'` → default sort of lists (by pickup date, ascending).
- `state` Selection with `default='pending'`.
- `line_ids` One2many (`kebab.order.line`, inverse `order_id`). `sale_order_ids` One2many to `sale.order` (inverse `kebab_order_id`).
- `amount_total`: `compute` + **`store=True`**:
  ```python
  @api.depends('line_ids', 'line_ids.subtotal')
  ```
  Stored means it is saved in the database (so it can be listed, searched, grouped). `line_ids.subtotal` covers changes in a line; `line_ids` covers adding/removing lines.

**State methods.** Pattern used in all four:
```python
def action_mark_ready(self):
    for order in self:                # self can be MANY records
        if order.state == 'preparing':  # only valid ones change
            order.state = 'ready'
    return True
```
- This is what makes the **server action on the list** work: records in another state are silently ignored. Example: 2 preparing + 1 pending → 2 become Ready, 1 stays Pending.
- `action_start_preparation` also raises `UserError` if there are no lines (message the user sees).
- `action_cancel` does **not** touch quotations (as asked).
- No method goes backwards, and nothing touches stock or confirms sales.

**`action_create_quotation`** (the button):
1. `ensure_one()` → this method works on exactly one record.
2. Must be `pending` and have lines → else `UserError`.
3. If a quotation already exists → returns a **warning notification** (`display_notification`) and creates nothing (no duplicates).
4. Otherwise creates a `sale.order` (draft by default) with `partner_id`, `user_id = self.env.user`, `kebab_order_id`, and one line per kebab line using `Command.create({...})`.
   - product (`product.product`), quantity, **the price saved in the order line** (`price_unit`).
   - A menu is **one** line (it is one product), not three.
   - **No `sudo()`**: the employee group implies the Sales "own documents" group, so the user's own permissions are enough.
5. Returns an `ir.actions.act_window` with `res_id` → opens the new quotation form.

### 3.3 `kebab_order_line.py`

- `order_id`: `required=True, ondelete='cascade'` → deleting the order deletes its lines.
- `product_id` → `product.product` (the variant, that's what `sale.order.line` uses) with a domain through the template: `('product_tmpl_id.kebab_kind', 'in', [...])`.
- `quantity` Integer `default=1`; `unit_price` Float; `subtotal` stored compute = `quantity * unit_price`.
- `onchange product_id` proposes `product_id.list_price`, or `0.0` if the product is removed. The user can edit it afterwards. Because the price is a **stored field** of the line, the order keeps it even if the menu changes later.
- Constraints (all `ValidationError`): quantity > 0; price ≥ 0; the product must belong to Kebab Shop (`kebab_kind` not empty).

### 3.4 `sale_order.py` and `res_partner.py`

```python
kebab_order_id = fields.Many2one('kebab.order', ondelete='restrict', copy=False, index=True)
kebab_order_ids = fields.One2many('kebab.order', 'partner_id')
```
- `ondelete='restrict'` → the database **refuses** to delete a kebab order that has a quotation. That is why the manager "can delete an order without a linked quotation" but not one with it. If the quotation is deleted from Sales, the link disappears and a new one can be created.
- The One2many needs its **inverse Many2one** to exist (`partner_id` on `kebab.order`).

---

## 4. Security explained

Three layers. **All three are needed**; hiding a button is not security.

### 4.1 Groups (`security.xml`)
- **Empleado Kebab** → `implied_ids`: internal user (`base.group_user`) + Sales own documents (`sales_team.group_sale_salesman`).
- **Responsable Kebab** → implies Empleado + Sales all documents (`sales_team.group_sale_salesman_all_leads`). `users` adds admin/root so the admin sees the app.
- *Implied* = having the manager group automatically gives the employee group.

### 4.2 Access rights (`ir.model.access.csv`) — "can this group read/write/create/delete this model?"

| Model | Group | read | write | create | delete |
|---|---|---|---|---|---|
| kebab.order | Employee | 1 | 1 | 1 | **0** |
| kebab.order | Manager | 1 | 1 | 1 | 1 |
| kebab.order.line | Employee | 1 | 1 | 1 | 1 |
| kebab.order.line | Manager | 1 | 1 | 1 | 1 |

Column order in the CSV: `perm_read, perm_write, perm_create, perm_unlink`.

### 4.3 Record rules (`ir.rule`) — "WHICH records of that model?"
- Employee, `kebab.order`: `[('create_uid', '=', user.id)]` → only their own.
- Employee, `kebab.order.line`: `[('order_id.create_uid', '=', user.id)]` → lines of their own orders.
- Manager: `[(1, '=', 1)]` → everything.
- Rules are tied to **groups** (not global). Group rules for the same model are combined with **OR**; the manager is also an employee, so own-OR-all = all. A **global** rule (no group) would be combined with AND and the manager could not widen it.

Why both ACL and rule on the delete? The ACL says "employees cannot delete orders at all"; the rule is applied to all four operations as the exercise says.

---

## 5. Views and XPath (the riskiest part)

### 5.1 How inheritance works
```xml
<record id="..." model="ir.ui.view">
    <field name="model">product.template</field>
    <field name="inherit_id" ref="product.product_template_form_view"/>
    <field name="arch" type="xml">
        <xpath expr="//notebook" position="inside"> ... </xpath>
```
We **never copy** the standard form. We say "find this node, and put this here".

| `position` | Effect |
|---|---|
| `inside` | as the last child of the node |
| `after` / `before` | next to the node |
| `replace` | replaces it |
| `attributes` | changes attributes (`<attribute name="invisible">1</attribute>`) |

### 5.2 Where each inheritance points

| What | Inherits | XPath | Position |
|---|---|---|---|
| Product tab | `product.product_template_form_view` | `//notebook` | `inside` (= last tab) |
| `kebab_order_id` in quotation | `sale.view_order_form` | `//field[@name='partner_id']` | `after` |
| Tab in contact | `base.view_partner_form` | `//notebook` | `inside` |

### 5.3 HOW TO FIND THE RIGHT NODE (what the teacher said)
1. Activate **developer mode** (Settings → Activate the developer mode, or `?debug=1` in the URL).
2. Open the form → bug icon → **Edit View: Form** / "Computed Architecture" (*Arquitectura calculada*).
3. Search the field or tab. Check the exact name, e.g. `partner_id`, and that it is **the first** match (an XPath takes the first).
4. If your XPath fails on install: `Element '<xpath ...>' cannot be located in parent view`. Fix the expression with what you see there.

### 5.4 Odoo 18 syntax (differences from older tutorials)
- `<list>` instead of `<tree>`; `view_mode` is `list,form`.
- `invisible="state != 'pending'"` and `readonly="..."` / `required="..."` directly. **No `attrs=`** anymore.
- The field used in an expression **must be in the view** (that's why `sale_order_ids` is in the Ventas tab).

### 5.5 What each view does
- **Product form tab**: type first; a group "Composición del menú" with `invisible="kebab_kind != 'menu'"`. `required="kebab_kind == 'menu'"` makes components mandatory only for menus.
- **Two actions** on `product.template`:
  - Productos: `domain` = main/side/drink; `context` `default_kebab_kind: main`.
  - Menús: `domain` = menu; `context` **`{'default_kebab_kind': 'menu'}`** → a new menu already has type Menú.
  - `ir.actions.act_window.view` records bind a **specific list** and form to each action (the lists show different columns: Menús shows savings).
- **Order form**: `<header>` has the buttons (each with `invisible` for the states where they are not valid) and the `statusbar` (non-clickable → the state can't be edited directly). Fields and lines are `readonly="state != 'pending'"`. Tabs: **Artículos** (editable list `editable="bottom"` + total in `oe_subtotal_footer`), **Observaciones**, **Ventas**.
- **Search view**: fields to search; `filter`s with `domain`; `Mis encargos` uses `uid` (current user); `group_by` in `context`.
- **Server action** (`ir.actions.server`): `binding_model_id` makes it appear in the **Actions** menu; `binding_view_types = list`; `state = code`; `records.action_mark_ready()` (`records` = selected records).
- **Menus**: parent `Kebab Shop` with `groups`; children `Carta` (→ `Productos`, `Menús`) and `Encargos`.

---

## 6. Initial and demo data
- `data/kebab_data.xml` has `noupdate="1"` (Odoo won't overwrite them when you update the module). Products are `type=consu`, `sale_ok`, **no variants**.
- Menus use `ref="product_kebab_clasico"` etc. (XML IDs). Components are defined **above** the menus.
- Demo: 1 contact + 2 orders. Lines use `search="[('product_tmpl_id', '=', ref('kebab_shop.product_menu_kebab'))]"` because lines point to `product.product` (the variant), and we only have XML IDs for the templates. **Unit prices are written** in the demo because onchange doesn't run when loading data.
- No users or passwords in demo (as requested).

---

## 7. Install and test

```bash
# install (first time)
./odoo-bin -c odoo.conf -d YOURDB -i kebab_shop
# after changing PYTHON or XML
./odoo-bin -c odoo.conf -d YOURDB -u kebab_shop
```
- Changed only **Python**? Restart the server (or `-u`). Changed **XML**? You need `-u kebab_shop`.
- Enable developer mode. Create 3 users in Settings → Users: Employee A, Employee B, Manager (give each the Kebab group). Do NOT use superuser mode to test security.

**Client's acceptance table → what to check:**

| Case | Check |
|---|---|
| Carta | Menú Kebab shows savings **1.00**. Potatoes → 2.50 → **1.50**. Save a menu without drink → rejected |
| Order | 2 × Menú Kebab + 1 × Dürüm = **22.50**. Change qty/price → total updates. Qty 0 / negative price → rejected |
| Kitchen | Empty order: *Empezar preparación* fails with a message. Preparing → Ready → Delivered. List: select 3 (2 preparing + 1 pending) → Actions → *Marcar como listos* → only the 2 change |
| Quotation | Pending order with lines → *Crear presupuesto* → draft with the same lines/prices, form opens. Go back, button is gone. Delete the quote → link disappears, can create again |
| Security | A can't see B's orders (and vice versa); both can create their own. Manager sees all and can delete an order **without** a quote |
| Integration | Contact has the Kebab Shop tab with orders; quotation shows the order under the customer; a normal contact/quote works |

---

## 8. "IF THE TEACHER ASKS ME TO..." (the part to use in the exam)

**General recipe for any change:** *Python (field/rule) → XML (view/search) → maybe security → upgrade `-u`.*

### 8.1 Add a field to the order (e.g. `phone`, `priority`, `discount`)
1. `models/kebab_order.py`: `phone = fields.Char(string='Teléfono')`
2. `views/kebab_order_views.xml`: add `<field name="phone"/>` in the form, and in list/search if asked.
3. `-u kebab_shop`.

### 8.2 Make a field required / read-only / default
```python
name = fields.Char(required=True)            # required
notes = fields.Text(readonly=True)           # readonly
priority = fields.Selection([...], default='normal')
quantity = fields.Integer(default=1)
```
In the view only: `<field name="x" required="state == 'pending'"/>`.

### 8.3 Add a new state (e.g. `paid`)
1. Add `('paid', 'Pagado')` to the `state` Selection list.
2. Add a method `action_pay` with the same pattern (`for order in self: if order.state == 'delivered': order.state = 'paid'`).
3. Add `<button name="action_pay" ... invisible="state != 'delivered'"/>` in the header; add `paid` to `statusbar_visible`.
4. Optional: a filter in the search view.

### 8.4 Add a new button / action
Python: a method returning `True`. XML: `<button name="method_name" string="..." type="object" invisible="..."/>`.

### 8.5 Add a validation / constraint
```python
@api.constrains('quantity')
def _check_max_quantity(self):
    for line in self:
        if line.quantity > 50:
            raise ValidationError(_("Máximo 50 unidades por línea."))
```
Remember: constraint = real protection, onchange = convenience, domain = only helps the dropdown.

### 8.6 Add a computed field
```python
vat_amount = fields.Float(compute='_compute_vat', store=True)

@api.depends('amount_total')
def _compute_vat(self):
    for order in self:
        order.vat_amount = order.amount_total * 0.21
```
`store=True` if it must be searchable/groupable; without it, it is computed on the fly.

### 8.7 Change a business rule / number
- Menu savings formula → `_compute_kebab_savings`.
- Line price rule → `_check_unit_price` (`< 0` → `<= 0` if zero should be rejected).
- Border words: "mayor que cero" = `<= 0` is the error; "no negativo" = `< 0` is the error.

### 8.8 Add a field to an existing standard form
Same as the contact tab: inherit with `inherit_id` + XPath:
```xml
<xpath expr="//field[@name='partner_id']" position="after">
    <field name="my_field"/>
</xpath>
```
Don't forget to define `my_field` in a Python `_inherit` model.

### 8.9 Add a filter / group by
```xml
<filter name="f_big" string="Grandes" domain="[('amount_total', '>', 50)]"/>
<filter name="g_pickup" string="Recogida" context="{'group_by': 'pickup_at:day'}"/>
```
Careful: inside an XML attribute `>` is allowed, but `<` must be written `&lt;` (e.g. `domain="[('amount_total', '&lt;', 10)]"`).

### 8.10 Change the list order or default columns
`_order = 'pickup_at desc'` in the model; add/remove `<field>` in the `<list>`.

### 8.11 Add a menu / another action
```xml
<menuitem id="menu_x" name="Nuevo" parent="menu_kebab_root" action="action_x" sequence="30"/>
```
The action must exist (loaded before, or in an earlier file in the manifest).

### 8.12 Change permissions
- Let employees delete orders → in the CSV set the last column to `1` for the employee row.
- Let employees see everything → change the rule domain to `[(1, '=', 1)]`.
- New group → add a `res.groups` record, a CSV row and (if needed) an `ir.rule`.

### 8.13 Auto-number the reference (sequence)
```python
name = fields.Char(required=True, copy=False, default=lambda self: _('New'))
@api.model_create_multi
def create(self, vals_list):
    for vals in vals_list:
        if vals.get('name', _('New')) == _('New'):
            vals['name'] = self.env['ir.sequence'].next_by_code('kebab.order') or _('New')
    return super().create(vals_list)
```
+ an `ir.sequence` record in `data/`.

### 8.14 Add a related field (shows data from another record)
```python
partner_phone = fields.Char(related='partner_id.phone', string='Teléfono cliente')
```

### 8.15 Add a field to the line and use it in the quotation
Add it to `kebab.order.line`, to the inline `<list>`, and to the `Command.create({...})` dictionary in `action_create_quotation` (key must be a real `sale.order.line` field).

---

## 9. Mini-glossary

| Word | Meaning |
|---|---|
| `fields.Many2one` | link to ONE record of another model (a dropdown) |
| `fields.One2many` | list of records that point back to this one (needs the inverse Many2one) |
| `compute` / `store` | calculated field / saved in DB |
| `@api.depends` | when to recompute |
| `@api.constrains` | validation on save → `ValidationError` |
| `@api.onchange` | UI convenience in the form, not a protection |
| `ValidationError` / `UserError` | validation failure / business-rule message |
| `ondelete` | what happens to the link when the target is deleted: `cascade`, `restrict`, `set null` |
| `self` | recordset (may have several records) → always loop |
| `ensure_one()` | require exactly 1 record |
| `Command.create({...})` | create a child record inside a One2many write |
| `ir.rule` | record-level security |
| `ir.model.access` | model-level security (CRUD) |
| `noupdate="1"` | don't overwrite on module update |
| `XML ID` | `module.name`, used in `ref="..."` |

---

## 10. Common errors and fixes

| Message | Cause / fix |
|---|---|
| `External ID not found: kebab_shop.xxx` | The file that defines it is loaded **after** the one using it → fix the manifest order |
| `Element '<xpath ...>' cannot be located in parent view` | Wrong XPath → inspect the *Computed Architecture* and fix `expr` |
| `Invalid view type: 'tree'` | Odoo 18 uses `<list>` / `list` |
| `attrs` ignored or error | Use `invisible="..."` directly in 18 |
| Field `x` used in `invisible` is not in the view | Add the field to the view (can be `invisible`/`readonly`) |
| `AccessError` | Missing ACL row or a rule filters it → check the CSV and the `ir.rule` |
| Change in XML not visible | Run `-u kebab_shop` |
| Change in Python not visible | Restart the server |
| CSV `External ID` error | `model_id/id` must be `model_kebab_order` (`model_` + name with `_` instead of `.`) |
| Typo in a field name | Same as in the Python course: reread the names before running |

---

## 11. If something in my solution does not match YOUR Odoo
1. **Employee/Manager catalogue permissions.** The text says "permisos de catálogo necesarios" for the manager. I gave `sales_team.group_sale_salesman_all_leads`. If the manager must create/edit products and gets an `AccessError`, add `(4, ref('sales_team.group_sale_manager'))` to the manager's `implied_ids` (or ask which group your teacher expects).
2. **Product form XPath.** I inherit `product.product_template_form_view` (the form the *only form* view is built from). If your Ventas → Productos form doesn't show the tab, check the computed architecture.
3. **File names.** My file names (`views/kebab_order_views.xml`, `data/kebab_data.xml`, …) are my guess. If your starter project has other names, copy the content into **his** files and keep the manifest list identical to his file names.
