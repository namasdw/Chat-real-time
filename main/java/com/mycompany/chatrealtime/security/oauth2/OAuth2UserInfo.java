package com.mycompany.chatrealtime.security.oauth2;

import java.util.Map;

public class OAuth2UserInfo {
    protected Map<String, Object> attributes;

    public OAuth2UserInfo(Map<String, Object> attributes) {
        this.attributes = attributes;
    }

    public Map<String, Object> getAttributes() {
        return attributes;
    }

    public String getId() {
        return null;
    }

    public String getName() {
        return null;
    }

    public String getEmail() {
        return null;
    }

    public String getImageUrl() {
        return null;
    }
}
