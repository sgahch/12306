package org.opengoofy.index12306.biz.ticketservice;

import java.util.ArrayList;
import java.util.List;

// 1. 责任链模式示例：订单审核流程
// 抽象处理器
abstract class OrderHandler {
    protected OrderHandler nextHandler;

    public void setNextHandler(OrderHandler nextHandler) {
        this.nextHandler = nextHandler;
    }

    public abstract boolean handle(Order order);
}

// 金额校验处理器
class AmountHandler extends OrderHandler {
    @Override
    public boolean handle(Order order) {
        System.out.println("校验订单金额...");
        if (order.getAmount() <= 0) {
            System.out.println("订单金额无效");
            return false;
        }
        System.out.println("订单金额校验通过");
        if (nextHandler != null) {
            return nextHandler.handle(order);
        }
        return true;
    }
}

// 库存校验处理器
class StockHandler extends OrderHandler {
    @Override
    public boolean handle(Order order) {
        System.out.println("校验库存...");
        if (order.getQuantity() <= 0) {
            System.out.println("库存不足");
            return false;
        }
        System.out.println("库存校验通过");
        if (nextHandler != null) {
            return nextHandler.handle(order);
        }
        return true;
    }
}

// 订单类
class Order {
    private double amount;
    private int quantity;

    public Order(double amount, int quantity) {
        this.amount = amount;
        this.quantity = quantity;
    }

    public double getAmount() { return amount; }
    public int getQuantity() { return quantity; }
}

// 2. 策略模式示例：支付方式
// 支付策略接口
interface PaymentStrategy {
    void pay(double amount);
}

// 微信支付
class WechatPayment implements PaymentStrategy {
    @Override
    public void pay(double amount) {
        System.out.println("使用微信支付了 " + amount + " 元");
    }
}

// 支付宝支付
class AlipayPayment implements PaymentStrategy {
    @Override
    public void pay(double amount) {
        System.out.println("使用支付宝支付了 " + amount + " 元");
    }
}

// 支付上下文
class PaymentContext {
    private PaymentStrategy strategy;

    public PaymentContext(PaymentStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(PaymentStrategy strategy) {
        this.strategy = strategy;
    }

    public void pay(double amount) {
        strategy.pay(amount);
    }
}

// 3. 建造者模式示例：复杂订单构建
// 复杂订单类
class ComplexOrder {
    private String productName;
    private double price;
    private int quantity;
    private String address;
    private List<String> promotions;

    public ComplexOrder(String productName, double price, int quantity,
                        String address, List<String> promotions) {
        this.productName = productName;
        this.price = price;
        this.quantity = quantity;
        this.address = address;
        this.promotions = promotions;
    }

    @Override
    public String toString() {
        return "订单信息：\n" +
                "商品：" + productName + "\n" +
                "单价：" + price + "\n" +
                "数量：" + quantity + "\n" +
                "地址：" + address + "\n" +
                "优惠：" + promotions;
    }
}

// 建造者接口
interface OrderBuilder {
    OrderBuilder setProductName(String name);
    OrderBuilder setPrice(double price);
    OrderBuilder setQuantity(int quantity);
    OrderBuilder setAddress(String address);
    OrderBuilder addPromotion(String promotion);
    ComplexOrder build();
}

// 具体建造者
class ConcreteOrderBuilder implements OrderBuilder {
    private String productName;
    private double price;
    private int quantity;
    private String address;
    private List<String> promotions = new ArrayList<>();

    @Override
    public OrderBuilder setProductName(String name) {
        this.productName = name;
        return this;
    }

    @Override
    public OrderBuilder setPrice(double price) {
        this.price = price;
        return this;
    }

    @Override
    public OrderBuilder setQuantity(int quantity) {
        this.quantity = quantity;
        return this;
    }

    @Override
    public OrderBuilder setAddress(String address) {
        this.address = address;
        return this;
    }

    @Override
    public OrderBuilder addPromotion(String promotion) {
        promotions.add(promotion);
        return this;
    }

    @Override
    public ComplexOrder build() {
        return new ComplexOrder(productName, price, quantity, address, promotions);
    }
}

// 指挥者
class OrderDirector {
    private OrderBuilder builder;

    public OrderDirector(OrderBuilder builder) {
        this.builder = builder;
    }

    public ComplexOrder constructStandardOrder() {
        return builder.setProductName("标准商品")
                .setPrice(99.9)
                .setQuantity(1)
                .setAddress("默认地址")
                .addPromotion("新用户优惠")
                .build();
    }
}

// 4. 模板方法模式示例：订单处理流程
// 抽象模板类
abstract class OrderProcessTemplate {
    // 模板方法，定义流程骨架
    public final void processOrder() {
        validateOrder();
        calculatePrice();
        processPayment();
        handleShipping();
        sendNotification();
    }

    // 具体方法，所有子类共用
    private void validateOrder() {
        System.out.println("验证订单基本信息");
    }

    // 抽象方法，子类实现
    protected abstract void calculatePrice();

    // 抽象方法，子类实现
    protected abstract void processPayment();

    // 钩子方法，子类可以覆盖
    protected void handleShipping() {
        System.out.println("使用标准物流配送");
    }

    // 具体方法，所有子类共用
    private void sendNotification() {
        System.out.println("发送订单确认通知");
    }
}

// 实体商品订单处理
class PhysicalOrderProcessor extends OrderProcessTemplate {
    @Override
    protected void calculatePrice() {
        System.out.println("计算商品价格 + 包装费");
    }

    @Override
    protected void processPayment() {
        System.out.println("处理实体商品支付");
    }

    @Override
    protected void handleShipping() {
        System.out.println("使用快递配送实体商品");
    }
}

// 数字商品订单处理
class DigitalOrderProcessor extends OrderProcessTemplate {
    @Override
    protected void calculatePrice() {
        System.out.println("计算数字商品价格");
    }

    @Override
    protected void processPayment() {
        System.out.println("处理数字商品支付");
    }

    // 数字商品不需要物流，覆盖钩子方法
    @Override
    protected void handleShipping() {
        System.out.println("提供数字商品下载链接");
    }
}

// 测试类
public class DesignPatternExamples {
    public static void main(String[] args) {
        System.out.println("=== 测试责任链模式 ===");
        OrderHandler amountHandler = new AmountHandler();
        OrderHandler stockHandler = new StockHandler();
        amountHandler.setNextHandler(stockHandler);

        Order order = new Order(100.0, 5);
        boolean result = amountHandler.handle(order);
        System.out.println("订单审核结果: " + (result ? "通过" : "失败") + "\n");

        System.out.println("=== 测试策略模式 ===");
        PaymentContext context = new PaymentContext(new WechatPayment());
        context.pay(299.0);
        context.setStrategy(new AlipayPayment());
        context.pay(Double.parseDouble(159.0 + "\n"));

        System.out.println("=== 测试建造者模式 ===");
        OrderBuilder builder = new ConcreteOrderBuilder();
        OrderDirector director = new OrderDirector(builder);
        ComplexOrder standardOrder = director.constructStandardOrder();
        System.out.println(standardOrder);

        ComplexOrder customOrder = builder.setProductName("定制商品")
                .setPrice(199.9)
                .setQuantity(2)
                .setAddress("自定义地址")
                .addPromotion("满减优惠")
                .addPromotion("折扣券")
                .build();
        System.out.println(customOrder + "\n");

        System.out.println("=== 测试模板方法模式 ===");
        OrderProcessTemplate physicalOrder = new PhysicalOrderProcessor();
        System.out.println("处理实体商品订单:");
        physicalOrder.processOrder();

        System.out.println("\n处理数字商品订单:");
        OrderProcessTemplate digitalOrder = new DigitalOrderProcessor();
        digitalOrder.processOrder();
    }
}
