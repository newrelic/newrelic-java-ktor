package com.newrelic.instrumentation.labs.ktor.client;

import com.newrelic.api.agent.HttpParameters;
import kotlin.coroutines.Continuation;

import java.util.HashSet;
import java.util.Set;

public class KtorClientUtils {

    private static final Set<String> LEAF_CLIENTS = new HashSet<>();
    private static final String HTTP_STATEMENT_INNER_PREFIX = "io.ktor.client.statement.HttpStatement$";

    static {
        LEAF_CLIENTS.add("CIOEngine");
        LEAF_CLIENTS.add("JavaHttpEngine");
    }

    public static boolean needsLeaf(String engine) {
        return LEAF_CLIENTS.contains(engine);
    }

    public static <T> NRContinuationWrapper<T> getContinuationWrapper(Continuation<T> continuation, HttpParameters httpParameters) {
        if (continuation == null || continuation instanceof NRContinuationWrapper || isStateMachineResume(continuation)) {
            return null;
        }
        return new NRContinuationWrapper<>(continuation, httpParameters);
    }

    /*
     * Kotlin compiles a suspend function into a state machine. When it resumes, it calls the
     * same method again and passes its own continuation (e.g. HttpStatement$execute$1).
     * The method checks that class to know it is a resume. If we wrap it, the check fails,
     * the method starts again from the top and sends a new request (endless loop).
     */
    public static boolean isStateMachineResume(Continuation<?> continuation) {
        return continuation.getClass().getName().startsWith(HTTP_STATEMENT_INNER_PREFIX);
    }


}
