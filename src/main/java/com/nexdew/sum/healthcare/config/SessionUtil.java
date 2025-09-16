package com.nexdew.sum.healthcare.config;

import com.launchdarkly.shaded.javax.annotation.Nonnull;
import com.launchdarkly.shaded.javax.annotation.Nullable;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.http.HttpSession;

@Slf4j
public class SessionUtil {

    private static final String USER_ID = "USER_ID";

    private SessionUtil(){}

    @Nullable
    public static String getCurrentUserId(HttpSession httpSession){ return (String) httpSession.getAttribute(USER_ID);}

    @Nonnull
    public static void setCurrentUserId(HttpSession session, @Nonnull String userId){ session.setAttribute(USER_ID, userId);}

}
