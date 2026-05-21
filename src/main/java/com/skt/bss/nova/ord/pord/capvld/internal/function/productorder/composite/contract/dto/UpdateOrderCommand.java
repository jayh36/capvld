package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.contract.dto;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.DateRange;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.Note;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.OrderRelationship;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.OrderSet;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.RelatedParty;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.OrderType;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.SchedulingType;

import java.util.List;

/**
 * 주문 임시저장 커맨드.
 * DRAFT 상태에서 수정 가능한 모든 필드 포함. null 전달 시 해당 필드는 변경하지 않음.
 */
public record UpdateOrderCommand(
        String customerId,
        OrderType orderType,
        SchedulingType schedulingType,
        DateRange reservationDate,
        List<RelatedParty> relatedParties,
        List<OrderRelationship> orderRelationships,
        List<OrderSet> orderSets,
        List<Note> notes
) {}
