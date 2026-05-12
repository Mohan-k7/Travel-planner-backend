package com.nomad.services.interfaces;

import java.util.List;

import com.nomad.dto.CardFinalizationRequestDTO;
import com.nomad.dto.NetBankingFinalizationRequestDTO;
import com.nomad.dto.PaymentInitiationRequestDTO;
import com.nomad.dto.PaymentResponseDTO;
import com.nomad.dto.UpiFinalizationRequestDTO;
import com.nomad.model.Payment;


public interface PaymentService {

    PaymentResponseDTO initiatePayment(PaymentInitiationRequestDTO initiationRequest);
    PaymentResponseDTO finalizeCardPayment(CardFinalizationRequestDTO request,Long paymentId);
    PaymentResponseDTO finalizeUpiPayment(UpiFinalizationRequestDTO request,Long paymentId);
    PaymentResponseDTO finalizeNetBankingPayment(NetBankingFinalizationRequestDTO request,Long paymentId);
    PaymentResponseDTO getPaymentDetails(Long paymentId);
    
    public List<Payment> getMyPayments(int userId);
}