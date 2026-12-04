package com.fjsimon.uberweisung.controller;

import com.fjsimon.uberweisung.domain.service.request.CreateTransactionRequest;
import com.fjsimon.uberweisung.domain.service.request.GetTransactionsRequest;
import com.fjsimon.uberweisung.domain.service.response.CreateTransactionResponse;
import com.fjsimon.uberweisung.domain.service.response.GetTransactionResponse;
import com.fjsimon.uberweisung.service.UberweisungService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/uberweisung")
@RequiredArgsConstructor
public class UberweisungController {

    private final UberweisungService uberweisungService;

    @GetMapping(
            value = "/account/{walletId}/transactions",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @PreAuthorize("hasAnyRole('ROLE_USER','ROLE_ADMIN')")
    @ResponseBody
    public List<GetTransactionResponse> getTransactionsByWalletId(@PathVariable("walletId") int walletId, Principal principal) {

        log.info("getTransactionsByWalletId");

        GetTransactionsRequest getTransactionsRequest = GetTransactionsRequest.
                builder().username(principal.getName()).walletId(walletId).build();

        return uberweisungService.getTransactions(getTransactionsRequest);
    }

    @GetMapping(
            value = "/account/globalId",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @PreAuthorize("hasAnyRole('ROLE_USER','ROLE_ADMIN')")
    @ResponseBody
    public String getGlobalId(Principal principal) {

        log.info("getGlobalId");

        return uberweisungService.generateGlobalId();
    }

    @PostMapping(
            value = "/account/{walletId}/transactions",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @PreAuthorize("hasAnyRole('ROLE_USER','ROLE_ADMIN')")
    @ResponseBody
    public CreateTransactionResponse createWalletTransaction(@PathVariable("walletId") int walletId,
                                                             @RequestBody CreateTransactionRequest createTransactionRequest) {

        log.info("createWalletTransaction");

        createTransactionRequest.setWalletId(walletId);
        return uberweisungService.createTransaction(createTransactionRequest);
    }

}
