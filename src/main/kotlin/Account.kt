package dev.pdp

import jakarta.persistence.*
import org.mapstruct.InheritInverseConfiguration
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.MappingConstants
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Controller
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.*
import java.math.BigDecimal

@Entity
@Table(name = "accounts")
class Account() {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0

    @Column(nullable = false)
    var userId: Long = 0

    @Column(nullable = false, columnDefinition = "numeric(10,2) default 0.00")
    var balance: BigDecimal = BigDecimal("0.00")
}

interface AccountRepository : CrudRepository<Account, Long> {

    @Query("select count (*) from Account a where a.userId = :userId")
    fun countByUserId(userId: Long): Int


    @Transactional
    @Modifying
    @Query(
        """update Account a set a.userId = :userId1, a.balance = :balance2
    where a.userId = :userId3 and a.balance = :balance4"""
    )
    fun updateUserIdAndBalanceByUserIdAndBalance(
        @Param("userId") userId: Long,
        @Param("balance") balance: BigDecimal,
        @Param("userId") userId1: Long,
        @Param("balance") balance1: BigDecimal
    ): Int


    @Transactional
    @Modifying
    @Query("update Account a set a.balance = :balance where a.userId = :userId")
    fun updateBalance(@Param("balance") balance: BigDecimal, @Param("userId") userId: Long): Int


    @Transactional
    @Modifying
    @Query("update Account a set a.balance = :balance where a.id = :id")
    fun updateBalanceById(@Param("balance") balance: BigDecimal, @Param("id") id: Long): Int
}

data class AccountDto(
    val userId: Long,
    )


@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
interface AccountMapper {
    @Mapping(source = "userId", target = "userId")
    fun toDto(accountDto: AccountDto): Account

    @InheritInverseConfiguration
    fun toAccountDto(account: Account): AccountDto
}

interface AccountService {
    fun save(userId: Long, accountDto: AccountDto): Account
    fun findById(id: Long): Account
    fun update(balance: BigDecimal,userId: Long)
}

@Controller
class AccountServiceImpl(
    private val userRepository: UserRepository,
    private val accountRepository: AccountRepository,
    private val mapper: AccountMapper,
) : AccountService {
    override fun save(userId: Long, accountDto: AccountDto): Account {
        var account = mapper.toDto(accountDto)
        var user = userRepository.findById(userId)
            .orElseThrow { RuntimeException("User not found  $userId") }
        var userAccounts = accountRepository.countByUserId(userId)
        if (userAccounts < 5 && !user.isComparate!!) {
            return accountRepository.save(account)
        }
        if (userAccounts < 10 && user.isComparate!!) {
            return accountRepository.save(account)
        }
        throw RuntimeException("account not created")
    }


    override fun findById(id: Long): Account {
        return accountRepository.findById(id).orElse(null)
    }

    override fun update(balance: BigDecimal, userId: Long) {
        accountRepository.updateBalance(balance, userId)
    }

}

@RestController
@RequestMapping("/api")
class AccountController(
    private val accountService: AccountService,
) {

    @PostMapping("/accounts/userId/{userId}")
    fun save(@PathVariable userId: Long): Account {
        val accountDto = AccountDto(userId)
        return accountService.save(userId,accountDto)
    }

    @GetMapping("/accounts/{id}")
    fun findById(@PathVariable id: Long): Account {
        return accountService.findById(id)
    }


}











