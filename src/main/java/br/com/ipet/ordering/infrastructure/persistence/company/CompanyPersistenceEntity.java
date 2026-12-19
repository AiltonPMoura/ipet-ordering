package br.com.ipet.ordering.infrastructure.persistence.company;

import br.com.ipet.ordering.infrastructure.persistence.commons.AddressEmbeddable;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(of = "id")
@Entity
@Table(name = "company")
public class CompanyPersistenceEntity {

    @Id
    @EqualsAndHashCode.Include
    private UUID id;

    private String companyName;
    private String document;
    private String phone;
    private String email;
    private OffsetDateTime registeredAt;

    @Embedded
    private AddressEmbeddable address;

}
