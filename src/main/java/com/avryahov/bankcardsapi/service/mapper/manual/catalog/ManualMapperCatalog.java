package com.avryahov.bankcardsapi.service.mapper.manual.catalog;

import com.avryahov.bankcardsapi.service.mapper.manual.card.CardManualMapper;
import com.avryahov.bankcardsapi.service.mapper.manual.user.UserManualMapper;
import org.springframework.stereotype.Component;

@Component
public class ManualMapperCatalog {

    private final UserManualMapper userMapper;
    private final CardManualMapper cardMapper;

    public ManualMapperCatalog(UserManualMapper userMapper, CardManualMapper cardMapper) {
        this.userMapper = userMapper;
        this.cardMapper = cardMapper;
    }

    public UserManualMapper userMapper() {
        return userMapper;
    }

    public CardManualMapper cardMapper() {
        return cardMapper;
    }
}
