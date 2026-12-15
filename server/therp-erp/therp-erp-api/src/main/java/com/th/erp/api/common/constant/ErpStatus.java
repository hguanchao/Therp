package com.th.erp.api.common.constant;

/**
 * ERP 业务状态与枚举码值
 */
public interface ErpStatus {

    interface PurchaseOrder {
        int DRAFT = 1;
        int SUBMITTED = 2;
        int APPROVED = 3;
        int PARTIALLY_RECEIVED = 4;
        int COMPLETED = 5;
        int CANCELLED = 6;
    }

    interface PurchaseReceipt {
        int DRAFT = 1;
        int POSTED = 2;
        int CANCELLED = 3;
        int REVERSED = 4;
    }

    interface Replenishment {
        int DRAFT = 1;
        int SUBMITTED = 2;
        int APPROVED = 3;
        int REJECTED = 4;
        int ALLOCATED = 5;
        int SHIPPED = 6;
        int RECEIVED = 7;
        int CLOSED = 8;
        int CANCELLED = 9;
    }

    interface Transfer {
        int CREATED = 1;
        int SHIPPED = 2;
        int PARTIALLY_RECEIVED = 3;
        int RECEIVED = 4;
        int CLOSED = 5;
    }

    interface StoreReceipt {
        int DRAFT = 1;
        int CONFIRMED = 2;
        int CANCELLED = 3;
        int DIFF_PENDING = 4;
    }

    interface InventoryAdjust {
        int DRAFT = 1;
        int POSTED = 2;
        int CANCELLED = 3;
    }

    interface InventoryAdjustType {
        int GAIN = 1;
        int LOSS = 2;
        int DAMAGE = 3;
    }

    interface PriceChange {
        int DRAFT = 1;
        int SUBMITTED = 2;
        int APPROVED = 3;
        int REJECTED = 4;
        int CANCELLED = 5;
    }

    interface PosShift {
        int OPEN = 1;
        int CLOSED = 2;
        int SETTLED = 3;
    }

    interface PosSale {
        int COMPLETED = 1;
        int PARTIALLY_RETURNED = 2;
        int RETURNED = 3;
        int CANCELLED = 4;
    }

    interface PosSaleType {
        int SALE = 1;
        int RETURN = 2;
    }

    interface SyncStatus {
        int PENDING = 1;
        int SYNCED = 2;
        int CONFLICT = 3;
    }

    interface Settlement {
        int PENDING = 1;
        int RECONCILING = 2;
        int DIFF_PENDING = 3;
        int CONFIRMED = 4;
        int POSTED = 5;
        int REVERSED = 6;
    }

    interface DiffStatus {
        int PENDING = 1;
        int APPROVED = 2;
        int REJECTED = 3;
    }

    interface Voucher {
        int DRAFT = 1;
        int POSTED = 2;
        int REVERSED = 3;
        int CANCELLED = 4;
    }

    interface FinancePeriod {
        int OPEN = 1;
        int CLOSED = 2;
    }

    interface PaymentMethod {
        int CASH = 1;
        int WECHAT = 2;
        int ALIPAY = 3;
    }

    interface WarehouseType {
        int DISTRIBUTION = 1;
        int STORE = 2;
    }

    interface InventoryTxnType {
        int IN = 1;
        int OUT = 2;
    }

    interface InventoryBizType {
        int PURCHASE_RECEIPT = 1;
        int PURCHASE_RECEIPT_REVERSE = 2;
        int TRANSFER_OUT = 3;
        int TRANSFER_IN = 4;
        int SALE_OUT = 5;
        int SALE_RETURN = 6;
        int ADJUST_IN = 7;
        int INITIAL_STOCK = 8;
        int ADJUST_OUT = 9;
    }

    interface AuditAction {
        int CREATE = 1;
        int UPDATE = 2;
        int DELETE = 3;
        int SUBMIT = 4;
        int APPROVE = 5;
        int POST = 6;
        int CANCEL = 7;
        int REVERSE = 8;
        int CONFIRM = 9;
        int LOGIN = 10;
        int LOGOUT = 11;
        int LOGIN_FAIL = 12;
        int REJECT = 13;
        int PRINT = 14;
        int OPEN = 15;
        int CLOSE = 16;
    }

    interface AuditBizType {
        int COMPANY = 1;
        int STORE = 2;
        int PRODUCT = 3;
        int SUPPLIER = 4;
        int WAREHOUSE = 5;
        int STORE_PRODUCT = 6;
        int PURCHASE_ORDER = 7;
        int PURCHASE_RECEIPT = 8;
        int REPLENISHMENT = 9;
        int TRANSFER = 10;
        int STORE_RECEIPT = 11;
        int POS_SHIFT = 12;
        int POS_SALE = 13;
        int SETTLEMENT = 14;
        int VOUCHER = 15;
        int AUTH = 16;
        int PRICE_CHANGE = 17;
        int REPORT_QUERY = 18;
        int INVENTORY_ADJUST = 19;
        int FINANCE_PERIOD = 20;
        int FINANCE_ACCOUNT = 21;
        int FINANCE_RULE = 22;
    }

    interface SequenceType {
        int PURCHASE_ORDER = 1;
        int PURCHASE_RECEIPT = 2;
        int REPLENISHMENT = 3;
        int TRANSFER = 4;
        int STORE_RECEIPT = 5;
        int POS_SHIFT = 6;
        int POS_SALE = 7;
        int INVENTORY_TXN = 8;
        int VOUCHER = 9;
        int INVENTORY_ADJUST = 10;
    }

    interface VoucherSource {
        int PURCHASE_RECEIPT = 1;
        int SETTLEMENT = 2;
        int REVERSAL = 3;
    }

    interface AccountCode {
        String INVENTORY = "1405";
        String PAYABLE = "2202";
        String INPUT_TAX = "22210101";
        String OUTPUT_TAX = "222101";
        String CASH = "1001";
        String BANK = "1002";
        String OTHER_MONEY = "1012";
        String REVENUE = "6001";
        String COST = "6401";
        String CASH_DIFF = "1901";
    }

    interface AccountCategory {
        int ASSET = 1;
        int LIABILITY = 2;
        int EQUITY = 3;
        int COST = 4;
        int PROFIT_LOSS = 5;
    }

    interface AccountDirection {
        int DEBIT = 1;
        int CREDIT = 2;
    }

    interface FinRuleBizType {
        int PURCHASE = 1;
        int SALES = 2;
        int SALES_COST = 3;
        int CASH_DIFF = 4;
        int PAYMENT_DIFF = 5;
    }

    interface ReportType {
        int STORE_SALES = 1;
        int PRODUCT_SALES = 2;
        int STORE_INVENTORY = 3;
        int REPLENISHMENT = 4;
        int DAILY_SETTLEMENT = 5;
        int STORE_PROFIT = 6;
    }

    interface ReportExportStatus {
        int PENDING = 0;
        int RUNNING = 1;
        int SUCCESS = 2;
        int FAILED = 3;
    }

    interface AiScene {
        int RECEIPT_EXTRACT = 1;
        int REPLENISHMENT = 2;
        int SETTLEMENT_ANOMALY = 3;
        int REPORT_QUERY = 4;
        int VOUCHER_SUGGEST = 5;
    }

    interface AiStatus {
        int SUCCESS = 1;
        int FAILED = 2;
        int TIMEOUT = 3;
        int RATE_LIMITED = 4;
    }

    interface AiSuggestionStatus {
        int PENDING = 1;
        int ACCEPTED = 2;
        int REJECTED = 3;
        int EXPIRED = 4;
    }

    interface AiFeedbackAction {
        int ACCEPT = 1;
        int REJECT = 2;
        int RATING = 3;
    }

    interface IdempotencyStatus {
        int PROCESSING = 1;
        int SUCCESS = 2;
        int FAILED = 3;
    }
}
