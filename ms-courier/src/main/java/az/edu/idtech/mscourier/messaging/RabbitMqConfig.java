package az.edu.idtech.mscourier.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.listener.RabbitListenerContainerFactory;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.autoconfigure.amqp.SimpleRabbitListenerContainerFactoryConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    public static final String EXCHANGE = "delivery.exchange";
    public static final String DLX      = "delivery.dlx";

    public static final String RK_ORDER_ASSIGNED  = "order.assigned";
    public static final String RK_ORDER_DELIVERED = "order.delivered";
    public static final String RK_ORDER_REJECTED  = "order.rejected";

    public static final String Q_ORDER_ASSIGNED  = "courier.order-assigned.queue";
    public static final String Q_ORDER_DELIVERED = "courier.order-delivered.queue";
    public static final String DLQ_ORDER_ASSIGNED  = "courier.order-assigned.dlq";
    public static final String Q_ORDER_REJECTED  = "courier.order-rejected.queue";
    public static final String DLQ_ORDER_DELIVERED = "courier.order-delivered.dlq";
    public static final String DLQ_ORDER_REJECTED  = "courier.order-rejected.dlq";

    @Bean
    public TopicExchange deliveryExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(DLX, true, false);
    }

    private Queue workQueue(String name) {
        return QueueBuilder.durable(name)
                .withArgument("x-dead-letter-exchange", DLX)
                .withArgument("x-dead-letter-routing-key", name)
                .build();
    }

    @Bean
    public Queue orderAssignedQueue() {
        return workQueue(Q_ORDER_ASSIGNED);
    }

    @Bean
    public Queue orderDeliveredQueue() {
        return workQueue(Q_ORDER_DELIVERED);
    }

    @Bean
    public Queue orderRejectedQueue() {
        return workQueue(Q_ORDER_REJECTED);
    }

    @Bean
    public Queue orderAssignedDlq() {
        return QueueBuilder.durable(DLQ_ORDER_ASSIGNED).build();
    }

    @Bean
    public Queue orderDeliveredDlq() {
        return QueueBuilder.durable(DLQ_ORDER_DELIVERED).build();
    }

    @Bean
    public Queue orderRejectedDlq() {
        return QueueBuilder.durable(DLQ_ORDER_REJECTED).build();
    }

    @Bean
    public Binding bindAssigned() {
        return BindingBuilder.bind(orderAssignedQueue()).to(deliveryExchange()).with(RK_ORDER_ASSIGNED);
    }

    @Bean
    public Binding bindDelivered() {
        return BindingBuilder.bind(orderDeliveredQueue()).to(deliveryExchange()).with(RK_ORDER_DELIVERED);
    }

    @Bean
    public Binding bindRejected() {
        return BindingBuilder.bind(orderRejectedQueue()).to(deliveryExchange()).with(RK_ORDER_REJECTED);
    }

    @Bean
    public Binding bindAssignedDlq() {
        return BindingBuilder.bind(orderAssignedDlq()).to(deadLetterExchange()).with(Q_ORDER_ASSIGNED);
    }

    @Bean
    public Binding bindDeliveredDlq() {
        return BindingBuilder.bind(orderDeliveredDlq()).to(deadLetterExchange()).with(Q_ORDER_DELIVERED);
    }

    @Bean
    public Binding bindRejectedDlq() {
        return BindingBuilder.bind(orderRejectedDlq()).to(deadLetterExchange()).with(Q_ORDER_REJECTED);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        DefaultJackson2JavaTypeMapper typeMapper = new DefaultJackson2JavaTypeMapper();
        typeMapper.setTypePrecedence(Jackson2JavaTypeMapper.TypePrecedence.INFERRED);
        typeMapper.setTrustedPackages("*");
        converter.setJavaTypeMapper(typeMapper);
        return converter;
    }

    @Bean
    public RabbitListenerContainerFactory<?> rabbitListenerContainerFactory(
            SimpleRabbitListenerContainerFactoryConfigurer configurer,
            ConnectionFactory connectionFactory,
            MessageConverter jsonMessageConverter) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        configurer.configure(factory, connectionFactory);
        factory.setMessageConverter(jsonMessageConverter);
        factory.setDefaultRequeueRejected(false);
        return factory;
    }
}