from odoo import _, api, fields, models
from odoo.exceptions import ValidationError


class KebabOrderLine(models.Model):
    _name = 'kebab.order.line'
    _description = 'Línea de encargo Kebab Shop'

    order_id = fields.Many2one('kebab.order', string='Encargo', required=True, ondelete='cascade')
    product_id = fields.Many2one(
        'product.product', string='Producto', required=True,
        domain=[('active', '=', True), ('sale_ok', '=', True),
                ('product_tmpl_id.kebab_kind', 'in', ['main', 'side', 'drink', 'menu'])])
    quantity = fields.Integer(string='Cantidad', required=True, default=1)
    unit_price = fields.Float(string='Precio unidad')
    subtotal = fields.Float(string='Subtotal', compute='_compute_subtotal', store=True)

    @api.depends('quantity', 'unit_price')
    def _compute_subtotal(self):
        for line in self:
            line.subtotal = line.quantity * line.unit_price

    @api.onchange('product_id')
    def _onchange_product_id(self):
        # Proposes the catalogue price; the user can edit it afterwards.
        self.unit_price = self.product_id.list_price if self.product_id else 0.0

    @api.constrains('quantity')
    def _check_quantity(self):
        for line in self:
            if line.quantity <= 0:
                raise ValidationError(_("La cantidad debe ser mayor que cero."))

    @api.constrains('unit_price')
    def _check_unit_price(self):
        for line in self:
            if line.unit_price < 0:
                raise ValidationError(_("El precio unitario no puede ser negativo."))

    @api.constrains('product_id')
    def _check_product_is_kebab(self):
        for line in self:
            if not line.product_id.product_tmpl_id.kebab_kind:
                raise ValidationError(
                    _("«%s» no es un producto de Kebab Shop.", line.product_id.display_name))
