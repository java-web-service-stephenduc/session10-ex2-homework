package com.re.ex.service;

import com.re.ex.dto.CreateAccountRequest;
import com.re.ex.dto.CreateOrderRequest;
import com.re.ex.dto.PayRequest;
import com.re.ex.entity.Order;
import com.re.ex.entity.User;
import com.re.ex.entity.UserAccount;
import com.re.ex.repository.OrderRepository;
import com.re.ex.repository.UserAccountRepository;
import com.re.ex.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private static final String ORDER_PENDING = "PENDING";
    private static final String ORDER_PAID = "PAID";

    private final UserRepository userRepository;
    private final UserAccountRepository userAccountRepository;
    private final OrderRepository orderRepository;

    @Transactional
    public UserAccount createAccount(CreateAccountRequest request) {
        try {
            User user = userRepository.findById(request.getUserId())
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng"));

            userAccountRepository.findByUser_Id(user.getId()).ifPresent(existingAccount -> {
                throw new IllegalStateException("Người dùng đã có tài khoản thanh toán");
            });

            UserAccount createdAccount = userAccountRepository.save(UserAccount.builder()
                    .user(user)
                    .balance(request.getBalance())
                    .build());

            log.info("Tạo tài khoản thành công cho userId={}, balance={}", request.getUserId(), request.getBalance());
            return createdAccount;
        } catch (IllegalArgumentException | IllegalStateException e) {
            log.warn("Tạo tài khoản thất bại: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Lỗi hệ thống khi tạo tài khoản", e);
            throw e;
        }
    }

    @Transactional
    public Order createOrder(CreateOrderRequest request) {
        try {
            User user = userRepository.findById(request.getUserId())
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng"));

            Order createdOrder = orderRepository.save(Order.builder()
                    .user(user)
                    .totalAmount(request.getTotalAmount())
                    .status(ORDER_PENDING)
                    .build());

            log.info("Tạo đơn hàng thành công cho userId={}, orderId={}, totalAmount={}", request.getUserId(),
                    createdOrder.getId(), request.getTotalAmount());
            return createdOrder;
        } catch (IllegalArgumentException e) {
            log.warn("Tạo đơn hàng thất bại: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Lỗi hệ thống khi tạo đơn hàng", e);
            throw e;
        }
    }

    @Transactional
    public Order pay(PayRequest request) {
        try {
            if (request.getAmount() == null) {
                throw new IllegalArgumentException("Số tiền thanh toán không hợp lệ");
            }

            if (Double.compare(request.getAmount(), 9999D) == 0) {
                throw new RuntimeException("Đứt kết nối DB");
            }

            User user = userRepository.findById(request.getUserId())
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng"));

            Order order = orderRepository.findById(request.getOrderId())
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng"));

            if (order.getUser() == null || !order.getUser().getId().equals(user.getId())) {
                throw new IllegalStateException("Đơn hàng không thuộc về người dùng này");
            }

            if (ORDER_PAID.equalsIgnoreCase(order.getStatus())) {
                throw new IllegalStateException("Đơn hàng đã được thanh toán");
            }

            if (request.getAmount() <= 0) {
                throw new IllegalArgumentException("Số tiền thanh toán không hợp lệ");
            }

            if (Double.compare(request.getAmount(), order.getTotalAmount()) != 0) {
                throw new IllegalStateException("Số tiền thanh toán không khớp với giá trị đơn hàng");
            }

            UserAccount account = userAccountRepository.findByUser_Id(user.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản thanh toán"));

            if (account.getBalance() == null || account.getBalance() < request.getAmount()) {
                throw new IllegalStateException("Số dư không đủ để thanh toán");
            }

            account.setBalance(account.getBalance() - request.getAmount());
            order.setStatus(ORDER_PAID);

            userAccountRepository.save(account);
            Order savedOrder = orderRepository.save(order);

            log.info("Thanh toán hợp lệ cho orderId={}, userId={}, amount={}, balanceAfter={}", request.getOrderId(),
                    request.getUserId(), request.getAmount(), account.getBalance());
            return savedOrder;
        } catch (IllegalArgumentException | IllegalStateException e) {
            log.warn("Thanh toán thất bại: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Lỗi hệ thống trong quá trình thanh toán", e);
            throw e;
        }
    }
}