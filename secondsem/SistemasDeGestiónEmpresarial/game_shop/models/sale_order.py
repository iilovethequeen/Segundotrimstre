from odoo import fields, models


class SaleOrder(models.Model):
    _inherit = "sale.order"

    game_order_id = fields.Many2one(
        comodel_name="game.order",
        string="Reserva de origen",
        ondelete="restrict",
        readonly=True,
    )
