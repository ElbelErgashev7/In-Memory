package dev.pdp


import org.springframework.stereotype.Service
import org.springframework.web.bind.annotation.*
import java.math.BigDecimal


interface TransactionService {
    fun setDeposit(accountId: Long, amount: BigDecimal)
    fun getWithdraw(accountId: Long): Account
    fun pay(fromAccountId: Long, toAccountId: Long, amount: BigDecimal)
}

@Service
class TransactionImpl(private val accountRepository: AccountRepository) : TransactionService {
    override fun setDeposit(accountId: Long, amount: BigDecimal) {
        accountRepository.updateBalanceById(amount, accountId)
    }

    override fun getWithdraw(accountId: Long): Account {
        return accountRepository.findById(accountId)
            .orElseThrow { RuntimeException("Account not found") }
    }

    override fun pay(fromAccountId: Long, toAccountId: Long, amount: BigDecimal) {
        var account = accountRepository.findById(fromAccountId)
            .orElseThrow { RuntimeException("Account not found") }
        if (account.balance.compareTo(amount) >= 0) {
            var result = account.balance.plus(amount)
            accountRepository.updateBalanceById(account.balance.plus(amount), toAccountId)
            accountRepository.updateBalanceById(account.balance.minus(amount), fromAccountId)
        }
    }
}


@RestController
@RequestMapping("/api/transactions")
class Controller(private val transactionService: TransactionService) {


    @PostMapping("/deposit/{accountId}")
    fun setDeposit(@PathVariable accountId: Long, @RequestParam amount: BigDecimal) {
        return transactionService.setDeposit(accountId, amount)
    }

    @GetMapping("/withdraw/{accountId}")
    fun getWithdraw(@PathVariable accountId: Long): Account? {
        return transactionService.getWithdraw(accountId)
    }

    @PostMapping("/transfer/{fromAccountId}/{toAccountId}")
    fun pay(
        @PathVariable fromAccountId: Long,
        @PathVariable toAccountId: Long,
        @RequestParam amount: BigDecimal
    ) {
        return transactionService.pay(fromAccountId, toAccountId, amount)
    }


}




