package br.com.ipet.ordering.application.checkout;

import br.com.ipet.ordering.domain.model.FieldValidator;
import br.com.ipet.ordering.domain.model.commons.valueobject.Company;
import br.com.ipet.ordering.domain.model.commons.valueobject.ZipCode;
import br.com.ipet.ordering.domain.model.company.Companies;
import br.com.ipet.ordering.domain.model.commons.id.CompanyId;
import br.com.ipet.ordering.domain.model.company.CompanyNotFoundException;
import br.com.ipet.ordering.domain.model.customer.CustomerAddressId;
import br.com.ipet.ordering.domain.model.commons.id.CustomerId;
import br.com.ipet.ordering.domain.model.customer.CustomerNotFoundException;
import br.com.ipet.ordering.domain.model.customer.Customers;
import br.com.ipet.ordering.domain.model.commons.valueobject.Billing;
import br.com.ipet.ordering.domain.model.order.CheckoutService;
import br.com.ipet.ordering.domain.model.order.DeliveryCompany;
import br.com.ipet.ordering.domain.model.order.Orders;
import br.com.ipet.ordering.domain.model.commons.enums.PaymentMethod;
import br.com.ipet.ordering.domain.model.order.Shipping;
import br.com.ipet.ordering.domain.model.commons.routing.RoutePricingService;
import br.com.ipet.ordering.domain.model.shoppingcart.ShoppingCartId;
import br.com.ipet.ordering.domain.model.shoppingcart.ShoppingCartNotFoundException;
import br.com.ipet.ordering.domain.model.shoppingcart.ShoppingCarts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CheckoutApplicationService {

    private final Orders orders;
    private final CheckoutService checkoutService;
    private final ShoppingCarts shoppingCarts;
    private final Companies companies;
    private final Customers customers;
    private final RoutePricingService routePricingService;

    public UUID checkout(OrderInput input) {
        FieldValidator.requiresNonNull("input", input);

        var shoppingCart = shoppingCarts.ofId(new ShoppingCartId(input.getShoppingCartId()))
                .orElseThrow(() -> new ShoppingCartNotFoundException(""));

        var company = companies.ofId(new CompanyId(input.getCompanyId()))
                .orElseThrow(() -> new CompanyNotFoundException(input.getCompanyId().toString()));

        var customer = customers.ofId(new CustomerId(input.getCustomerId()))
                .orElseThrow(() -> new CustomerNotFoundException(""));

        var customerAddress = customer.findAddress(new CustomerAddressId(input.getCustomerAddressId()));

        var shippingCost = this.calculateShippingCost(company.address().zipCode(), customerAddress.zipCode());

        var order = checkoutService.checkout(
                shoppingCart,
                new CustomerId(customer.id().value()),
                new CompanyId(company.id().value()),
                Billing.builder()
                        .fullName(customer.fullName())
                        .document(customer.document())
                        .email(customer.email())
                        .phone(customer.phone())
                        .address(customer.principalAddress())
                        .build(),
                Shipping.builder()
                        .address(customerAddress)
                        .cost(shippingCost.cost())
                        .expectedDate(shippingCost.expectedDate())
                        .build(),
                new DeliveryCompany(Company.builder()
                        .companyName(company.name())
                        .document(company.document())
                        .email(company.email())
                        .phone(company.phone())
                        .address(company.address())
                        .build()
                ),
                PaymentMethod.valueOf(input.getPaymentMethod())
        );

        orders.add(order);

        return order.id().value();
    }

    private RoutePricingService.CalculationResult calculateShippingCost(ZipCode origin, ZipCode destiny) {
        return routePricingService.calculate(RoutePricingService.CalculationRequest.builder()
                .origin(origin)
                .destination(destiny)
                .build());
    }

}
