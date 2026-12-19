package com.hulkhiretech.payment.repository;


import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hulkhiretech.payment.entity.MerchantPaymentRequestEntity;



public interface MerchantPaymentRequestRepository
        extends JpaRepository<MerchantPaymentRequestEntity, Long> {

    long countByEndUserIdAndCreatedAtAfter(String endUserId, LocalDateTime starTime);

    //boolean existsByMerchantTxnReference(String merchantTxnReference);

}
