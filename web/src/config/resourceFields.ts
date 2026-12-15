export type FieldType =
  | 'text'
  | 'textarea'
  | 'number'
  | 'select'
  | 'date'
  | 'datetime'
  | 'password'

export interface SelectOption {
  label: string
  value: string | number
}

export interface FormField {
  key: string
  label: string
  type?: FieldType
  required?: boolean
  source?: string
  options?: SelectOption[]
  precision?: number
  min?: number
  max?: number
  placeholder?: string
}

const statusOptions: SelectOption[] = [
  { label: '停用', value: 0 },
  { label: '启用', value: 1 },
]

const yesNoOptions: SelectOption[] = [
  { label: '否', value: 0 },
  { label: '是', value: 1 },
]

export const masterDataFields: Record<string, FormField[]> = {
  companies: [
    { key: 'code', label: '公司编码', required: true },
    { key: 'name', label: '公司名称', required: true },
    { key: 'taxNo', label: '税号' },
    { key: 'status', label: '状态', type: 'select', options: statusOptions },
    { key: 'address', label: '地址' },
    { key: 'remark', label: '备注', type: 'textarea' },
  ],
  products: [
    { key: 'code', label: '商品编码', required: true },
    { key: 'name', label: '商品名称', required: true },
    { key: 'category', label: '商品品类' },
    { key: 'genericName', label: '通用名' },
    { key: 'spec', label: '规格' },
    { key: 'dosageForm', label: '剂型' },
    { key: 'manufacturer', label: '生产厂家' },
    { key: 'approvalNo', label: '批准文号' },
    {
      key: 'prescriptionType',
      label: '处方类型',
      type: 'select',
      options: [
        { label: '其他', value: 0 },
        { label: '处方药', value: 1 },
        { label: '非处方药', value: 2 },
      ],
    },
    { key: 'storageCondition', label: '储存条件' },
    { key: 'unit', label: '基本单位', required: true },
    { key: 'taxRate', label: '税率(%)', type: 'number', precision: 2, min: 0, max: 100 },
    { key: 'batchManaged', label: '批次管理', type: 'select', options: yesNoOptions },
    { key: 'expiryWarnDays', label: '效期预警天数', type: 'number', min: 0 },
    { key: 'status', label: '状态', type: 'select', options: statusOptions },
    { key: 'remark', label: '备注', type: 'textarea' },
  ],
  stores: [
    { key: 'companyId', label: '所属公司', type: 'select', source: 'companies', required: true },
    { key: 'regionId', label: '所属区域', type: 'select', source: 'regions' },
    { key: 'code', label: '门店编码', required: true },
    { key: 'name', label: '门店名称', required: true },
    { key: 'priceGroup', label: '价格组' },
    { key: 'status', label: '状态', type: 'select', options: statusOptions },
    { key: 'address', label: '地址' },
    { key: 'contactName', label: '联系人' },
    { key: 'contactPhone', label: '联系电话' },
    { key: 'remark', label: '备注', type: 'textarea' },
  ],
  suppliers: [
    { key: 'code', label: '供应商编码', required: true },
    { key: 'name', label: '供应商名称', required: true },
    { key: 'taxNo', label: '税号' },
    { key: 'contactName', label: '联系人' },
    { key: 'contactPhone', label: '联系电话' },
    { key: 'paymentDays', label: '账期(天)', type: 'number', min: 0 },
    { key: 'qualificationExpiryDate', label: '资质有效期', type: 'date' },
    { key: 'status', label: '状态', type: 'select', options: statusOptions },
    { key: 'address', label: '地址' },
    { key: 'remark', label: '备注', type: 'textarea' },
  ],
  warehouses: [
    { key: 'companyId', label: '所属公司', type: 'select', source: 'companies', required: true },
    { key: 'code', label: '仓库编码', required: true },
    { key: 'name', label: '仓库名称', required: true },
    {
      key: 'warehouseType',
      label: '仓库类型',
      type: 'select',
      required: true,
      options: [
        { label: '配送仓', value: 1 },
        { label: '门店仓', value: 2 },
      ],
    },
    { key: 'storeId', label: '所属门店', type: 'select', source: 'stores' },
    { key: 'allowNegativeStock', label: '允许负库存', type: 'select', options: yesNoOptions },
    { key: 'status', label: '状态', type: 'select', options: statusOptions },
    { key: 'address', label: '地址' },
  ],
  'store-products': [
    { key: 'companyId', label: '所属公司', type: 'select', source: 'companies', required: true },
    { key: 'storeId', label: '门店', type: 'select', source: 'stores', required: true },
    { key: 'productId', label: '商品', type: 'select', source: 'products', required: true },
    { key: 'retailPrice', label: '零售价', type: 'number', precision: 2, min: 0, required: true },
    { key: 'effectiveStart', label: '生效开始', type: 'datetime', required: true },
    { key: 'effectiveEnd', label: '生效结束', type: 'datetime' },
    { key: 'status', label: '状态', type: 'select', options: statusOptions },
  ],
  'product-barcodes': [
    { key: 'productId', label: '商品', type: 'select', source: 'products', required: true },
    { key: 'barcode', label: '条码', required: true },
    { key: 'unit', label: '包装单位', required: true },
    { key: 'conversionRate', label: '换算率', type: 'number', precision: 4, min: 0.0001, required: true },
    { key: 'status', label: '状态', type: 'select', options: statusOptions },
  ],
}

export const systemFields: Record<string, FormField[]> = {
  config: [
    { key: 'name', label: '参数名称', required: true },
    { key: 'code', label: '参数键名', required: true },
    { key: 'value', label: '参数值', required: true },
    { key: 'isInternal', label: '系统内置', type: 'select', options: yesNoOptions },
  ],
  dict: [
    { key: 'parentId', label: '上级ID', type: 'number', min: 0 },
    { key: 'code', label: '字典编码', required: true },
    { key: 'label', label: '字典名称', required: true },
    { key: 'value', label: '字典值', required: true },
    { key: 'sort', label: '排序', type: 'number', min: 0 },
    { key: 'status', label: '状态', type: 'select', options: statusOptions },
  ],
  dept: [
    { key: 'parentId', label: '上级ID', type: 'number', min: 0 },
    { key: 'code', label: '部门编码', required: true },
    { key: 'name', label: '部门名称', required: true },
    { key: 'status', label: '状态', type: 'select', options: statusOptions },
    { key: 'sort', label: '排序', type: 'number', min: 0 },
  ],
  menu: [
    { key: 'parentId', label: '上级ID', type: 'number', min: 0 },
    { key: 'name', label: '菜单名称', required: true },
    {
      key: 'type',
      label: '类型',
      type: 'select',
      options: [
        { label: '目录', value: 0 },
        { label: '菜单', value: 1 },
        { label: '按钮', value: 2 },
      ],
    },
    { key: 'icon', label: '图标' },
    { key: 'path', label: '路由路径' },
    { key: 'component', label: '组件' },
    { key: 'perms', label: '权限标识' },
    { key: 'isShow', label: '显示', type: 'select', options: yesNoOptions },
    { key: 'isFrame', label: '外链', type: 'select', options: yesNoOptions },
    { key: 'isCache', label: '缓存', type: 'select', options: yesNoOptions },
    { key: 'status', label: '状态', type: 'select', options: statusOptions },
    { key: 'sort', label: '排序', type: 'number', min: 0 },
  ],
  post: [
    { key: 'tenantId', label: '租户编码', placeholder: '000000' },
    { key: 'code', label: '岗位编码', required: true },
    { key: 'name', label: '岗位名称', required: true },
    { key: 'status', label: '状态', type: 'select', options: statusOptions },
    { key: 'sort', label: '排序', type: 'number', min: 0 },
  ],
  region: [
    { key: 'parentId', label: '上级ID', type: 'number', min: 0 },
    { key: 'code', label: '区域编码', required: true },
    { key: 'name', label: '区域名称', required: true },
    { key: 'sort', label: '排序', type: 'number', min: 0 },
    { key: 'status', label: '状态', type: 'select', options: statusOptions },
  ],
  tenant: [
    { key: 'code', label: '租户编码', required: true },
    { key: 'name', label: '租户名称', required: true },
    { key: 'status', label: '状态', type: 'select', options: statusOptions },
  ],
  role: [
    { key: 'code', label: '角色编码', required: true },
    { key: 'name', label: '角色名称', required: true },
    { key: 'status', label: '状态', type: 'select', options: statusOptions },
    { key: 'sort', label: '排序', type: 'number', min: 0 },
    { key: 'remark', label: '备注', type: 'textarea' },
  ],
  user: [
    { key: 'account', label: '账号', required: true },
    { key: 'password', label: '密码', type: 'password', placeholder: '新增时留空使用默认密码' },
    { key: 'nickname', label: '昵称' },
    { key: 'email', label: '邮箱' },
    { key: 'phone', label: '手机' },
    { key: 'birthday', label: '生日', type: 'date' },
    {
      key: 'gender',
      label: '性别',
      type: 'select',
      options: [
        { label: '未知', value: 0 },
        { label: '男', value: 1 },
        { label: '女', value: 2 },
      ],
    },
    { key: 'address', label: '地址' },
    { key: 'status', label: '状态', type: 'select', options: statusOptions },
    { key: 'deptId', label: '所属部门id集合' },
    { key: 'postId', label: '任职岗位id集合' },
    { key: 'oauthId', label: '第三方认证id' },
    { key: 'roleId', label: '角色' },
  ],
}

export function createDefaultForm(fields: FormField[]): Record<string, unknown> {
  const form: Record<string, unknown> = {}
  for (const field of fields) {
    if (field.type === 'select') {
      form[field.key] = field.key === 'status'
        ? (field.options?.find((option) => option.value === 1)?.value ?? field.options?.[0]?.value)
        : field.options?.[0]?.value
    } else if (field.type === 'number') {
      form[field.key] = field.min ?? 0
    } else if (field.type === 'datetime') {
      form[field.key] = field.required ? new Date().toISOString().slice(0, 19).replace('T', ' ') : ''
    } else {
      form[field.key] = ''
    }
  }
  return form
}
