package com.avryahov.bankcardsapi.testsupport;

import com.avryahov.bankcardsapi.controller.metadata.AuthControllerMetadata;
import com.avryahov.bankcardsapi.controller.metadata.CardControllerMetadata;

public final class TestApiPaths {

    public static final String AUTH_REGISTER = AuthControllerMetadata.BASE_PATH + AuthControllerMetadata.REGISTER_PATH;
    public static final String AUTH_LOGIN = AuthControllerMetadata.BASE_PATH + AuthControllerMetadata.LOGIN_PATH;

    public static final String CARD_CREATE = CardControllerMetadata.BASE_PATH;
    public static final String CARD_SEARCH = CardControllerMetadata.BASE_PATH + CardControllerMetadata.SEARCH_PATH;
    public static final String CARD_MY_SEARCH = CardControllerMetadata.BASE_PATH + CardControllerMetadata.MY_SEARCH_PATH;
    public static final String CARD_MY_TRANSFER = CardControllerMetadata.BASE_PATH + CardControllerMetadata.MY_TRANSFER_PATH;

    private TestApiPaths() {
    }

    public static String cardById(long cardId) {
        return CardControllerMetadata.BASE_PATH + "/" + cardId;
    }

    public static String myCardById(long cardId) {
        return CardControllerMetadata.BASE_PATH + "/my/" + cardId;
    }

    public static String myCardBlock(long cardId) {
        return CardControllerMetadata.BASE_PATH + "/my/" + cardId + "/block";
    }
}
