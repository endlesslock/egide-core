package com.endlesslock.egide.core

/**
 * Decision logic for the remote-erase trigger. Deliberately **pure**: no Android and no network
 * dependency, so it is unit-testable on a host JVM (see `EraserResponseLogicTest`).
 *
 * Historically this trigger erased the device as soon as the HTTP response carried a **non-empty
 * body**, without ever looking at the **status code**. An error page returned by the hidden
 * service (a restart, a misconfigured reverse proxy, a default banner) also has a non-empty body,
 * which meant an **unwanted and irreversible** erase of a legitimate user's phone.
 *
 * The first fix was to look at the status code: an erase requires an HTTP **success** (2xx). This
 * removed the "error page means erase" case.
 *
 * **What this published function is, and what it is not.** It states the NECESSARY conditions only:
 * a 2xx status AND a non-empty body. It is not the complete rule the application applies: the
 * application also requires the body to be an expected order, which is not published here. Any
 * other body, a banner, an error page or a reverse proxy's default response included, erases
 * nothing. So when this function returns `false`, the application does not erase either; when it
 * returns `true`, the application erases only if the body is that expected order.
 *
 * **Design note on authentication, and it is deliberate.** The response is not signed at the
 * application layer. It does not need to be: the endpoint is a Tor onion address, and an onion
 * address is self-authenticating, since the address is derived from the service's public key.
 * Reaching that address at all is proof of talking to the holder of the corresponding private key.
 * Tor already provides the server authentication that an application-layer signature would add.
 *
 * Applying the decision, that is performing the erase, remains the caller's responsibility.
 */
object EraserResponseLogic {

    /**
     * Does a response from the remote-erase endpoint pass the NECESSARY conditions of an erase
     * order? See the class documentation: the application additionally requires the body to be an
     * expected order, which is not published here.
     *
     * @param httpCode the HTTP status code of the response, for example 200, 404, 500.
     * @param body the response body. May be `null` when absent or unreadable.
     * @return `true` if and only if the response is an HTTP **success** (2xx) AND has a
     *         **non-empty body**. `false` otherwise, so any non-2xx response is safe, including an
     *         error page with a body, and an empty or missing body is safe whatever the status.
     */
    fun shouldTriggerWipe(httpCode: Int, body: String?): Boolean {
        val isSuccess = httpCode in 200..299
        return isSuccess && !body.isNullOrEmpty()
    }
}
