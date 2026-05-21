package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.contract.ProductOrderQueryService;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.contract.dto.SearchOrderQuery;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.OrdBusinessErrorMessage;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.OrderItemProcessingHistory;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrder;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrderItem;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ValidationResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class ProductOrderQueryServiceImpl implements ProductOrderQueryService {

    private final Map<String, ProductOrder> store;

    @Override
    public Optional<ProductOrder> findById(String orderId) {
        return Optional.ofNullable(store.get(orderId));
    }

    @Override
    public List<ProductOrder> search(SearchOrderQuery query) {
        Stream<ProductOrder> stream = store.values().stream();
        if (query.tenantId() != null)       stream = stream.filter(o -> query.tenantId().equals(o.getTenantId()));
        if (query.customerId() != null)     stream = stream.filter(o -> query.customerId().equals(o.getCustomerId()));
        if (query.state() != null)          stream = stream.filter(o -> query.state() == o.getState());
        if (query.orderType() != null)      stream = stream.filter(o -> query.orderType() == o.getOrderType());
        if (query.schedulingType() != null) stream = stream.filter(o -> query.schedulingType() == o.getSchedulingType());
        return stream.toList();
    }

    @Override
    public List<ProductOrderItem> getOrderItemList(String orderId) {
        ProductOrder order = findOrThrow(orderId);
        return order.getOrderSet().stream()
                .flatMap(set -> set.getProductOrderItem().stream())
                .toList();
    }

    @Override
    public Optional<ProductOrderItem> getOrderItemDetail(String orderId, String itemId) {
        ProductOrder order = findOrThrow(orderId);
        return order.getOrderSet().stream()
                .flatMap(set -> set.getProductOrderItem().stream())
                .filter(item -> item.getId().equals(itemId))
                .findFirst();
    }

    @Override
    public List<OrderItemProcessingHistory> getProcessingHistory(String orderId, String itemId) {
        return getOrderItemDetail(orderId, itemId)
                .map(ProductOrderItem::getProcessingHistory)
                .orElse(List.of());
    }

    @Override
    public Optional<ValidationResult> getValidationResult(String orderId, String itemId) {
        return getOrderItemDetail(orderId, itemId)
                .map(ProductOrderItem::getValidationResult);
    }

    private ProductOrder findOrThrow(String orderId) {
        ProductOrder order = store.get(orderId);
        if (order == null) {
            throw new IllegalArgumentException(
                    OrdBusinessErrorMessage.ORDER_NOT_FOUND.message());
        }
        return order;
    }
}
