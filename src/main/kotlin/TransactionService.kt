package dev.pdp


import java.math.BigDecimal


interface Transaction{
    fun setDeposit(accountId: Long, amount: BigDecimal)
    fun getWithdraw(accountId: Long): Account
    fun pay(fromAccountId: Long, toAccountId: Long, amount: BigDecimal)
}


class TransactionImpl(private val accountRepository: AccountRepository) : Transaction{
    override fun setDeposit(accountId: Long, amount: BigDecimal) {
        var findById = accountRepository.findById(accountId)
        var account: Account = findById.get()
        if (account.balance.compareTo(amount) >= 0){
            accountRepository.updateBalanceById(amount,accountId)
        }
    }

    override fun getWithdraw(accountId: Long): Account {
    return accountRepository.findById(accountId).orElseThrow { RuntimeException("Account not found") }
    }

    override fun pay(fromAccountId: Long, toAccountId: Long, amount: BigDecimal) {
      var account =  accountRepository.findById(fromAccountId)
          .orElseThrow { RuntimeException("Account not found") }
     accountRepository
    }

}