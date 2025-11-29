package com.app.EcommerceSOA.security;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class GoogleVerifier {

    private final GoogleIdTokenVerifier verifier;

    public GoogleVerifier() {
        this.verifier = new GoogleIdTokenVerifier.Builder(
                new NetHttpTransport(),
                new GsonFactory())
                .setAudience(Collections.singletonList(
                        "889080541274-r737d3bp0s21s9b6qhun7v25f0ngur8j.apps.googleusercontent.com"))
                .build();
    }

    public GoogleIdToken.Payload verify(String token) throws Exception {
        GoogleIdToken idToken = verifier.verify(token);
        return idToken != null ? idToken.getPayload() : null;
    }
}
