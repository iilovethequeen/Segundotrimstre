from odoo import _, api, fields, models
from odoo.exceptions import ValidationError

KEBAB_KINDS = [
    ('main', 'Plato'),
    ('side', 'Acompañamiento'),
    ('drink', 'Bebida'),
    ('menu', 'Menú'),
]


class ProductTemplate(models.Model):
    _inherit = 'product.template'

    # No default: products that are not ours stay unclassified.
    kebab_kind = fields.Selection(KEBAB_KINDS, string='Tipo Kebab Shop')

    # The domain only helps the dropdown. The real protection is the constraint below.
    kebab_main_id = fields.Many2one(
        'product.template', string='Plato',
        domain=[('kebab_kind', '=', 'main'), ('active', '=', True), ('sale_ok', '=', True)])
    kebab_side_id = fields.Many2one(
        'product.template', string='Acompañamiento',
        domain=[('kebab_kind', '=', 'side'), ('active', '=', True), ('sale_ok', '=', True)])
    kebab_drink_id = fields.Many2one(
        'product.template', string='Bebida',
        domain=[('kebab_kind', '=', 'drink'), ('active', '=', True), ('sale_ok', '=', True)])

    # Computed, NOT stored, read-only (computed fields are read-only by default).
    kebab_savings = fields.Float(string='Ahorro', compute='_compute_kebab_savings')

    @api.depends('kebab_kind', 'list_price',
                 'kebab_main_id.list_price', 'kebab_side_id.list_price',
                 'kebab_drink_id.list_price')
    def _compute_kebab_savings(self):
        for template in self:
            if (template.kebab_kind == 'menu' and template.kebab_main_id
                    and template.kebab_side_id and template.kebab_drink_id):
                components = (template.kebab_main_id.list_price
                              + template.kebab_side_id.list_price
                              + template.kebab_drink_id.list_price)
                template.kebab_savings = components - template.list_price
            else:
                template.kebab_savings = 0.0

    @api.constrains('kebab_kind', 'kebab_main_id', 'kebab_side_id', 'kebab_drink_id')
    def _check_kebab_menu_components(self):
        expected = {
            'kebab_main_id': 'main',
            'kebab_side_id': 'side',
            'kebab_drink_id': 'drink',
        }
        for template in self:
            if template.kebab_kind != 'menu':
                continue
            for field_name, kind in expected.items():
                component = template[field_name]
                label = template._fields[field_name].string
                if not component:
                    raise ValidationError(
                        _("El menú «%s» necesita el componente: %s.", template.name, label))
                if component.kebab_kind != kind:
                    raise ValidationError(
                        _("El componente «%s» de «%s» no es del tipo correcto (%s).",
                          component.name, template.name, label))

    @api.constrains('kebab_kind', 'list_price')
    def _check_kebab_price(self):
        for template in self:
            if template.kebab_kind and template.list_price < 0:
                raise ValidationError(
                    _("El producto «%s» no puede tener precio de venta negativo.", template.name))

    @api.onchange('kebab_kind')
    def _onchange_kebab_kind(self):
        if self.kebab_kind != 'menu':
            self.kebab_main_id = False
            self.kebab_side_id = False
            self.kebab_drink_id = False
