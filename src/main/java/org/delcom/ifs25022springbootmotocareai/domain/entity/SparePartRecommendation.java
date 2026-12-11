package org.delcom.ifs25022springbootmotocareai.domain.entity;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public record SparePartRecommendation(String name, String reason) {

    public String tokopediaUrl() {
        return "https://www.tokopedia.com/search?st=product&q=" + encodedName();
    }

    public String shopeeUrl() {
        return "https://shopee.co.id/search?keyword=" + encodedName();
    }

    private String encodedName() {
        return URLEncoder.encode(name, StandardCharsets.UTF_8);
    }
}
