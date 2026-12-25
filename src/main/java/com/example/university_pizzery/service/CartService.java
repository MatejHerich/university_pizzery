package com.example.university_pizzery.service;

import com.example.university_pizzery.dto.cart.CartDto;
import com.example.university_pizzery.dto.cart.CartItemDto;
import com.example.university_pizzery.entity.CartItem;
import com.example.university_pizzery.entity.Customer;
import com.example.university_pizzery.entity.PizzaSize;
import com.example.university_pizzery.exception.BusinessRuleException;
import com.example.university_pizzery.exception.ObjectNotFoundException;
import com.example.university_pizzery.repository.CartItemRepository;
import com.example.university_pizzery.repository.CustomerRepository;
import com.example.university_pizzery.repository.PizzaSizeRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CartService {

    public static final int MAX_ITEM_QUANTITY = 20;

    private final CartItemRepository cartItemRepository;
    private final CustomerRepository customerRepository;
    private final PizzaSizeRepository pizzaSizeRepository;

    public CartService(CartItemRepository cartItemRepository,
                       CustomerRepository customerRepository,
                       PizzaSizeRepository pizzaSizeRepository) {
        this.cartItemRepository = cartItemRepository;
        this.customerRepository = customerRepository;
        this.pizzaSizeRepository = pizzaSizeRepository;
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('CUSTOMER') and #customerId == authentication.principal.id")
    public CartDto getCart(Integer customerId) {
        List<CartItemDto> items = cartItemRepository.findByCustomerIdOrderByIdAsc(customerId).stream()
                .map(CartItemDto::from)
                .toList();
        return CartDto.from(items);
    }

    @Transactional
    @PreAuthorize("hasRole('CUSTOMER') and #customerId == authentication.principal.id")
    public void addItem(Integer customerId, Integer pizzaSizeId, int quantity) {
        if (quantity < 1 || quantity > MAX_ITEM_QUANTITY) {
            throw new BusinessRuleException("Množstvo musí byť medzi 1 a " + MAX_ITEM_QUANTITY + " kusmi.");
        }

        PizzaSize pizzaSize = pizzaSizeRepository.findById(pizzaSizeId)
                .orElseThrow(() -> new ObjectNotFoundException("Veľkosť pizze", pizzaSizeId));

        if (!Boolean.TRUE.equals(pizzaSize.getActive()) || pizzaSize.getPizza().isDeleted()) {
            throw new BusinessRuleException("Túto pizzu alebo veľkosť momentálne nie je možné pridať do košíka.");
        }

        Optional<CartItem> existingOpt = cartItemRepository
                .findByCustomerIdAndPizzaSizeId(customerId, pizzaSizeId);

        if (existingOpt.isPresent()) {
            CartItem existing = existingOpt.get();
            int newQuantity = existing.getQuantity() + quantity;
            if (newQuantity > MAX_ITEM_QUANTITY) {
                throw new BusinessRuleException("V košíku môžete mať najviac " + MAX_ITEM_QUANTITY + " kusov z jednej položky.");
            }
            existing.setQuantity(newQuantity);
            cartItemRepository.save(existing);
        } else {
            Customer customer = customerRepository.findById(customerId)
                    .orElseThrow(() -> new ObjectNotFoundException("Zákazník", customerId));
            cartItemRepository.save(new CartItem(customer, pizzaSize, quantity));
        }
    }

    @Transactional
    @PreAuthorize("hasRole('CUSTOMER') and #customerId == authentication.principal.id")
    public void updateQuantity(Integer customerId, Integer cartItemId, int newQuantity) {
        CartItem item = cartItemRepository.findByIdAndCustomerId(cartItemId, customerId)
                .orElseThrow(() -> new ObjectNotFoundException("Položka košíka", cartItemId));

        if (newQuantity <= 0) {
            cartItemRepository.delete(item);
            return;
        }

        if (newQuantity > MAX_ITEM_QUANTITY) {
            throw new BusinessRuleException("Maximálny počet kusov z jednej položky je " + MAX_ITEM_QUANTITY + ".");
        }

        PizzaSize ps = item.getPizzaSize();
        if (!Boolean.TRUE.equals(ps.getActive()) || ps.getPizza().isDeleted()) {
            throw new BusinessRuleException("Táto položka už nie je dostupná. Odstráňte ju z košíka.");
        }

        item.setQuantity(newQuantity);
        cartItemRepository.save(item);
    }

    @Transactional
    @PreAuthorize("hasRole('CUSTOMER') and #customerId == authentication.principal.id")
    public void removeItem(Integer customerId, Integer cartItemId) {
        CartItem item = cartItemRepository.findByIdAndCustomerId(cartItemId, customerId)
                .orElseThrow(() -> new ObjectNotFoundException("Položka košíka", cartItemId));
        cartItemRepository.delete(item);
    }

    @Transactional
    @PreAuthorize("hasRole('CUSTOMER') and #customerId == authentication.principal.id")
    public void clearCart(Integer customerId) {
        cartItemRepository.deleteByCustomerId(customerId);
    }
}