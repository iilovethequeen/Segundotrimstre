from odoo import api, fields, models
from odoo.exceptions import ValidationError


class GameOrderLine(models.Model):
    _name = "game.order.line"
    _description = "Línea de Reserva de Videojuegos"

    order_id = fields.Many2one(
        comodel_name="game.order",
        string="Reserva",
        required=True,
        ondelete="cascade",
    )
    product_id = fields.Many2one(
        comodel_name="product.template",
        string="Producto",
        required=True,
    )
    quantity = fields.Integer(
        string="Cantidad",
        required=True,
        default=1,
    )
    price_unit = fields.Float(
        string="Precio unitario",
        required=True,
    )
    subtotal = fields.Float(
        string="Subtotal",
        compute="_compute_subtotal",
        store=True,
    )

    @api.depends("quantity", "price_unit")
    def _compute_subtotal(self):
        for line in self:
            line.subtotal = line.quantity * line.price_unit

    @api.onchange("product_id")
    def _onchange_product_id(self):
        if self.product_id:
            self.price_unit = self.product_id.list_price

    @api.constrains("quantity", "price_unit")
    def _check_quantity_and_price(self):
        for line in self:
            if line.quantity <= 0:
                raise ValidationError("La cantidad debe ser mayor que 0.")
            if line.price_unit < 0:
                raise ValidationError("El precio unitario no puede ser negativo.")
