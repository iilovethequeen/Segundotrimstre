from odoo import api, fields, models


class ResPartner(models.Model):
    _inherit = "res.partner"

    game_order_ids = fields.One2many(
        comodel_name="game.order",
        inverse_name="partner_id",
        string="Reservas de videojuegos",
    )
    game_order_count = fields.Integer(
        string="Número de reservas",
        compute="_compute_game_order_count",
    )

    @api.depends("game_order_ids")
    def _compute_game_order_count(self):
        for partner in self:
            partner.game_order_count = len(partner.game_order_ids)
