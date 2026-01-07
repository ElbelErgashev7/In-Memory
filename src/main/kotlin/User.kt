package dev.pdp

import jakarta.persistence.*
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.MappingConstants
import org.springframework.stereotype.Service
import org.springframework.web.bind.annotation.*
import java.util.Optional


@Entity
@Table(name = "users")
class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0

    @Column(nullable = false, unique = true)
    var username: String = ""

    @Column(nullable = false)
    var email: String = ""
    var isComparate: Boolean = false
}

data class UserDto(
    var username: String,
    var email: String,
    var isComparate: Boolean
)

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
interface UserMapper {

    @Mapping(source = "username", target = "username")
    @Mapping(source = "email", target = "email")
    @Mapping(source = "comparate", target = "comparate")
    fun toUser(UserDto: UserDto): User

}


interface UserService {
    fun save(userDto: UserDto): User

    fun findById(id: Long): Optional<User>

    fun findAll(): List<User>

}

@Service()
class ServiceImpl(
    private val userRepository: UserRepository,
    private val userMapper: UserMapper
) : UserService {
    override fun save(userDto: UserDto): User {
        val toUser = userMapper.toUser(userDto)
        return userRepository.save(toUser)
    }

    override fun findById(id: Long): Optional<User> {
        return userRepository.findById(id)
    }

    override fun findAll(): List<User> {
        return userRepository.findAll()
    }
}


@RestController
@RequestMapping("/api")
class UserController(private val userService: UserService) {

    @GetMapping("/users/{id}")
    fun getUser(@PathVariable("id") id: Long): Optional<User> {
        return userService.findById(id)
    }


    @PostMapping("/users")
    fun save(userDto: UserDto): User {
        return userService.save(userDto)
    }

    @GetMapping("/users")
    fun findAll(): List<User> {
        return userService.findAll()
    }
}








