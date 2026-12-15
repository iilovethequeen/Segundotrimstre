from odoo import fields, models


class SaleOrder(models.Model):
    _inherit = 'sale.order'

    # restrict: a kebab order that has a quotation cannot be deleted.
    kebab_order_id = fields.Many2one(
        'kebab.order', string='Encargo Kebab Shop',
        ondelete='restrict', copy=False, index=True)
