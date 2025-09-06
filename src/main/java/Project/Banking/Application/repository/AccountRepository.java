// AccountRepository.java
package Project.Banking.Application.repository;

import Project.Banking.Application.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, String> {
    Optional<Account> findByAccountNumber(String accountNumber);
    // We will add a method to find account by user ID later if needed
}