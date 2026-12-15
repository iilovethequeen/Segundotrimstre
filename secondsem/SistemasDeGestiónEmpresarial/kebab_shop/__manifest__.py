{
    'name': 'Kebab Shop',
    'version': '18.0.1.0.0',
    'category': 'Sales',
    'summary': 'Menu, combos and pickup orders for a kebab shop',
    'author': 'Student 2DAM',
    'license': 'LGPL-3',
    # sale pulls in sales_team (groups) and product; res.partner form lives in base
    'depends': ['base', 'product', 'sale'],
    # ORDER MATTERS: groups first, then access rights, then views, menus last, data last
    'data': [
        'security/security.xml',
        'security/ir.model.access.csv',
        'views/product_template_views.xml',
        'views/kebab_order_views.xml',
        'views/sale_order_views.xml',
        'views/res_partner_views.xml',
        'views/menus.xml',
        'data/kebab_data.xml',
    ],
    'demo': [
        'demo/kebab_demo.xml',
    ],
    'application': True,
    'installable': True,
}
