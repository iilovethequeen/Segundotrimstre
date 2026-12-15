from odoo import api, fields, models
from odoo.exceptions import ValidationError


class ProductTemplate(models.Model):
    _inherit = "product.template"

    game_kind = fields.Selection(
        selection=[
            ("game", "Videojuego"),
            ("console", "Consola"),
            ("accessory", "Accesorio"),
            ("pack", "Pack"),
        ],
        string="Tipo de producto",
        default="game",
        required=True,
    )
    pegi_age = fields.Integer(string="Edad mínima (PEGI)", default=3)

    pack_console_id = fields.Many2one(
        comodel_name="product.template",
        string="Consola del pack",
        domain="[('game_kind', '=', 'console')]",
    )
    pack_game_id = fields.Many2one(
        comodel_name="product.template",
        string="Videojuego del pack",
        domain="[('game_kind', '=', 'game')]",
    )
    pack_accessory_id = fields.Many2one(
        comodel_name="product.template",
        string="Accesorio del pack",
        domain="[('game_kind', '=', 'accessory')]",
    )

    pack_savings = fields.Float(
        string="Ahorro del pack",
        compute="_compute_pack_savings",
        store=True,
    )

    @api.depends(
        "game_kind",
        "list_price",
        "pack_console_id.list_price",
        "pack_game_id.list_price",
        "pack_accessory_id.list_price",
    )
    def _compute_pack_savings(self):
        for record in self:
            if (
                record.game_kind == "pack"
                and record.pack_console_id
                and record.pack_game_id
                and record.pack_accessory_id
            ):
                components_total = (
                    record.pack_console_id.list_price
                    + record.pack_game_id.list_price
                    + record.pack_accessory_id.list_price
                )
                record.pack_savings = components_total - record.list_price
            else:
                record.pack_savings = 0.0

    @api.onchange("game_kind")
    def _onchange_game_kind(self):
        if self.game_kind != "pack":
            self.pack_console_id = False
            self.pack_game_id = False
            self.pack_accessory_id = False

    @api.constrains("pegi_age")
    def _check_pegi_age(self):
        for record in self:
            if record.pegi_age < 0:
                raise ValidationError("La edad mínima PEGI no puede ser negativa.")

    @api.constrains(
        "game_kind", "pack_console_id", "pack_game_id", "pack_accessory_id"
    )
    def _check_pack_components(self):
        for record in self:
            if record.game_kind == "pack":
                if not (
                    record.pack_console_id
                    and record.pack_game_id
                    and record.pack_accessory_id
                ):
                    raise ValidationError(
                        "Un pack debe incluir consola, videojuego y accesorio."
                    )
                if record.pack_console_id.game_kind != "console":
                    raise ValidationError(
                        "El componente consola debe ser de tipo 'Consola'."
                    )
                if record.pack_game_id.game_kind != "game":
                    raise ValidationError(
                        "El componente videojuego debe ser de tipo 'Videojuego'."
                    )
                if record.pack_accessory_id.game_kind != "accessory":
                    raise ValidationError(
                        "El componente accesorio debe ser de tipo 'Accesorio'."
                    )
            else:
                if (
                    record.pack_console_id
                    or record.pack_game_id
                    or record.pack_accessory_id
                ):
                    raise ValidationError(
                        "Solo los productos de tipo 'Pack' pueden tener componentes asignados."
                    )
