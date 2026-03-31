package com.indenova.esigna.cyberblink.adapters.inbound.http;

import com.indenova.esigna.cyberblink.application.message.RetryFailedDestructionUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/access")
public class DestructionRecoveryController {

    private final RetryFailedDestructionUseCase retryFailedDestructionUseCase;

    public DestructionRecoveryController(RetryFailedDestructionUseCase retryFailedDestructionUseCase) {
        this.retryFailedDestructionUseCase = retryFailedDestructionUseCase;
    }

    @PostMapping("/{locator}/retry-destruction")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void retry(@PathVariable String locator) {
        retryFailedDestructionUseCase.execute(new RetryFailedDestructionUseCase.Command(locator));
    }
}