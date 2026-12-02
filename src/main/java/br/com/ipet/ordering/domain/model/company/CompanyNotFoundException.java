package br.com.ipet.ordering.domain.model.company;

import br.com.ipet.ordering.domain.model.DomainEntityNotFoundException;
import br.com.ipet.ordering.domain.model.MessageCode;

public class CompanyNotFoundException extends DomainEntityNotFoundException {
    public CompanyNotFoundException(String companyId) {
        super(MessageCode.Company.NOT_FOUND, companyId);
    }
}
