package com.turf.config;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.store.FileDataStoreFactory;
import com.google.api.services.calendar.Calendar;
import com.google.api.services.calendar.CalendarScopes;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.security.GeneralSecurityException;
import java.util.Collections;
import java.util.List;

public class CalendarConfig {
    private static final String APPLICATION_NAME = "My Calendar App";
    private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();
    private static final String TOKENS_DIRECTORY_PATH = "tokens";
    private static final List<String> SCOPES = Collections.singletonList(CalendarScopes.CALENDAR);
    private static final String CREDENTIALS_FILE_PATH = "/credentials.json";

    public static Calendar getCalendarService() {
        final NetHttpTransport HTTP_TRANSPORT;
        try {
            HTTP_TRANSPORT = GoogleNetHttpTransport.newTrustedTransport();

            // 1. Load client secrets
            InputStream in = CalendarConfig.class.getResourceAsStream(CREDENTIALS_FILE_PATH);
            if (in == null) {
                throw new FileNotFoundException("Resource not found: " + CREDENTIALS_FILE_PATH);
            }
            GoogleClientSecrets clientSecrets = GoogleClientSecrets.load(JSON_FACTORY, new InputStreamReader(in));

            // 2. Set up the File Store
            // Using "user.dir" ensures we look in the project folder, not somewhere random
            String currentDir = System.getProperty("user.dir");
            File tokenFolder = new File(currentDir, "tokens");
            FileDataStoreFactory dataStoreFactory = new FileDataStoreFactory(tokenFolder);

            // 3. Build the Flow
            GoogleAuthorizationCodeFlow flow = new GoogleAuthorizationCodeFlow.Builder(
                    HTTP_TRANSPORT, JSON_FACTORY, clientSecrets, SCOPES)
                    .setDataStoreFactory(dataStoreFactory)
                    .setAccessType("offline")
                    .build();

            // 4. Try to load existing credential
            Credential credential = flow.loadCredential("user");

            // 5. IF NULL: We need to sign in (Open Browser)
            if (credential == null) {
                System.out.println("No valid token found. Opening browser to login...");
                LocalServerReceiver receiver = new LocalServerReceiver.Builder().setPort(8888).build();
                // This line opens the browser and SAVES the token to the file
                credential = new AuthorizationCodeInstalledApp(flow, receiver).authorize("user");
            }

            // 6. Refresh if expired
            if (credential.getExpiresInSeconds() != null && credential.getExpiresInSeconds() < 60) {
                credential.refreshToken();
            }

            System.out.println("Success! Token loaded from: " + tokenFolder.getAbsolutePath());
            return new Calendar.Builder(HTTP_TRANSPORT, JSON_FACTORY, credential)
                    .setApplicationName(APPLICATION_NAME)
                    .build();
        } catch (GeneralSecurityException | IOException e) {
            throw new RuntimeException(e);
        }
    }

}