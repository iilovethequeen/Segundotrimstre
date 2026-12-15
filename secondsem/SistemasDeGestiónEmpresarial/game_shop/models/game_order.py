from odoo import api, fields, models
from odoo.exceptions import UserError, ValidationError


class GameOrder(models.Model):
    _name = "game.order"
    _description = "Reserva de Videojuegos"
    _order = "order_date desc, id desc"

    name = fields.Char(
        string="Referencia",
        required=True,
        default="Nuevo",
        copy=False,
    )
    partner_id = fields.Many2one(
        comodel_name="res.partner",
        string="Cliente",
        required=True,
    )
    platform = fields.Selection(
        selection=[
            ("ps5", "PlayStation 5"),
            ("xbox", "Xbox Series"),
            ("switch", "Nintendo Switch"),
            ("pc", "PC"),
        ],
        string="Plataforma",
        default="ps5",
        required=True,
    )
    order_date = fields.Datetime(
        string="Fecha de reserva",
        default=fields.Datetime.now,
        required=True,
    )
    state = fields.Selection(
        selection=[
            ("draft", "Borrador"),
            ("reserved", "Reservado"),
            ("ready", "Listo para recoger"),
            ("delivered", "Entregado"),
            ("cancelled", "Cancelado"),
        ],
        string="Estado",
        default="draft",
        required=True,
    )
    line_ids = fields.One2many(
        comodel_name="game.order.line",
        inverse_name="order_id",
        string="Líneas de reserva",
    )
    amount_total = fields.Float(
        string="Total",
        compute="_compute_amount_total",
        store=True,
    )
    sale_order_id = fields.Many2one(
        comodel_name="sale.order",
        string="Presupuesto asociado",
        readonly=True,
        copy=False,
    )

    @api.depends("line_ids.subtotal")
    def _compute_amount_total(self):
        for order in self:
            order.amount_total = sum(order.line_ids.mapped("subtotal"))

    @api.constrains("state", "line_ids")
    def _check_lines_and_state(self):
        for order in self:
            if order.state in ("reserved", "ready", "delivered") and not order.line_ids:
                raise ValidationError(
                    "No se puede confirmar o procesar una reserva sin líneas de producto."
                )

    def action_reserve(self):
        for order in self:
            if order.state != "draft":
                raise UserError("Solo se pueden reservar pedidos en estado Borrador.")
            order.state = "reserved"

    def action_ready(self):
        for order in self:
            if order.state != "reserved":
                raise UserError("Solo se pueden marcar como listos pedidos Reservados.")
            order.state = "ready"

    def action_deliver(self):
        for order in self:
            if order.state != "ready":
                raise UserError("Solo se pueden entregar pedidos que estén Listos.")
            order.state = "delivered"

    def action_cancel(self):
        for order in self:
            if order.state == "delivered":
                raise ValidationError("No se puede cancelar una reserva ya entregada.")
            order.state = "cancelled"

    def action_create_quotation(self):
        self.ensure_one()
        if self.sale_order_id:
            raise UserError(
                f"Esta reserva ya tiene un presupuesto asociado ({self.sale_order_id.name})."
            )
        if not self.line_ids:
            raise UserError("Añade al menos una línea antes de crear el presupuesto.")

        order_lines = []
        for line in self.line_ids:
            product = line.product_id.product_variant_id
            if not product:
                raise UserError(
                    f"El producto '{line.product_id.name}' no tiene una variante válida."
                )
            order_lines.append(
                (
                    0,
                    0,
                    {
                        "product_id": product.id,
                        "product_uom_qty": line.quantity,
                        "price_unit": line.price_unit,
                    },
                )
            )

        sale_order = self.env["sale.order"].create(
            {
                "partner_id": self.partner_id.id,
                "game_order_id": self.id,
                "order_line": order_lines,
            }
        )
        self.sale_order_id = sale_order.id

        return {
            "type": "ir.actions.act_window",
            "name": "Presupuesto",
            "res_model": "sale.order",
            "res_id": sale_order.id,
            "view_mode": "form",
            "target": "current",
        }
