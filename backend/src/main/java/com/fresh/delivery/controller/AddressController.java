package com.fresh.delivery.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fresh.delivery.entity.Address;
import com.fresh.delivery.mapper.AddressMapper;
import com.fresh.delivery.util.R;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressMapper addressMapper;

    private Long currentUserId() {
        return (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @GetMapping
    public R<List<Address>> list() {
        return R.ok(addressMapper.selectList(
                new LambdaQueryWrapper<Address>()
                        .eq(Address::getUserId, currentUserId())
                        .orderByDesc(Address::getIsDefault)
                        .orderByDesc(Address::getCreatedAt)));
    }

    @GetMapping("/{id}")
    public R<Address> detail(@PathVariable Long id) {
        Address address = addressMapper.selectOne(
                new LambdaQueryWrapper<Address>()
                        .eq(Address::getId, id)
                        .eq(Address::getUserId, currentUserId()));
        return address != null ? R.ok(address) : R.fail("地址不存在");
    }

    @PostMapping
    public R<?> add(@RequestBody Address address) {
        address.setUserId(currentUserId());
        if (address.getIsDefault() == 1) {
            clearDefault(currentUserId());
        }
        addressMapper.insert(address);
        return R.ok(address);
    }

    @PutMapping("/{id}")
    public R<?> update(@PathVariable Long id, @RequestBody Address address) {
        address.setId(id);
        address.setUserId(currentUserId());
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            clearDefault(currentUserId());
        }
        addressMapper.updateById(address);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        addressMapper.delete(new LambdaQueryWrapper<Address>()
                .eq(Address::getId, id)
                .eq(Address::getUserId, currentUserId()));
        return R.ok();
    }

    @PutMapping("/{id}/default")
    public R<?> setDefault(@PathVariable Long id) {
        Long userId = currentUserId();
        clearDefault(userId);
        addressMapper.update(null, new LambdaUpdateWrapper<Address>()
                .eq(Address::getId, id)
                .eq(Address::getUserId, userId)
                .set(Address::getIsDefault, 1));
        return R.ok();
    }

    private void clearDefault(Long userId) {
        addressMapper.update(null, new LambdaUpdateWrapper<Address>()
                .eq(Address::getUserId, userId)
                .set(Address::getIsDefault, 0));
    }
}
