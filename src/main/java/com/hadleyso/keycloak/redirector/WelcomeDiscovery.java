package com.hadleyso.keycloak.redirector;

import java.util.List;
import org.jboss.logging.Logger;
import org.keycloak.WebAuthnConstants;
import org.keycloak.authentication.AuthenticationFlowContext;
import org.keycloak.authentication.AuthenticationFlowError;
import org.keycloak.authentication.Authenticator;
import org.keycloak.authentication.authenticators.browser.WebAuthnConditionalUIAuthenticator;
import org.keycloak.forms.login.freemarker.model.LoginBean;
import org.keycloak.models.FederatedIdentityModel;
import org.keycloak.models.IdentityProviderModel;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.models.UserModel;
import org.keycloak.models.utils.KeycloakModelUtils;
import lombok.extern.jbosslog.JBossLog;


@JBossLog
public class WelcomeDiscovery implements Authenticator {
    private static final Logger logger = Logger.getLogger(WelcomeDiscovery.class);

    @Override
    public void close() {
    }

    @Override
    public void action(AuthenticationFlowContext context) {
        log.info("WelcomeDiscovery.action");

        WebAuthnConditionalUIAuthenticator webauthn =
            new WebAuthnConditionalUIAuthenticator(
                context.getSession(),
                ctx -> ctx.form()
                    .setAttribute("login", new LoginBean(null))
                    .createForm("redirector-form.ftl")
            );

        var formData = context.getHttpRequest().getDecodedFormParameters();

        // Handle passkey authentication first
        if (webauthn.isPasskeysEnabled() &&
            (formData.containsKey(WebAuthnConstants.AUTHENTICATOR_DATA) ||
            formData.containsKey(WebAuthnConstants.ERROR))) {

            webauthn.action(context);
            return;
        }

        String usernameOrEmail = formData.getFirst("username");

        if (logger.isTraceEnabled()) {
            logger.tracef("Passed username - ", usernameOrEmail);
        }

        if (usernameOrEmail == null || usernameOrEmail.length() <1 ) {
            context.failure(AuthenticationFlowError.UNKNOWN_USER);
            return;
        }

        UserModel user = KeycloakModelUtils.findUserByNameOrEmail(
            context.getSession(),
            context.getRealm(),
            usernameOrEmail
        );

        // Just continue when not exist
        if (user == null) {
            if (logger.isTraceEnabled()) {
                logger.tracef("User does not exist");
            }

            context.attempted();
            context.getAuthenticationSession().setClientNote("login_hint", usernameOrEmail);
            return;
        }
        
        // Get linked identity providers
        List<FederatedIdentityModel> linkedIdps =
            context.getSession().users()
                .getFederatedIdentitiesStream(context.getRealm(), user)
                .toList();

        // Continue when no linked
        if (linkedIdps.isEmpty()) {
            if (logger.isTraceEnabled()) {
                logger.tracef("No linked providers");
            }

            context.attempted();
            context.getAuthenticationSession().setClientNote("login_hint", usernameOrEmail);
            return;
        }

        // Get the first linked IdP
        String idpAlias = linkedIdps.get(0).getIdentityProvider();

        IdentityProviderModel idp = context.getSession()
            .identityProviders()
            .getByAlias(idpAlias);

        if (idp == null || !idp.isEnabled() || Boolean.TRUE.equals(idp.isLinkOnly())) {
            context.attempted();
            context.getAuthenticationSession().setClientNote("login_hint", usernameOrEmail);
            return;
        }

        new Redirector(context).redirectTo(idp);
    }

    @Override
    public void authenticate(AuthenticationFlowContext context) {
        log.info("WelcomeDiscovery.authenticate");

        WebAuthnConditionalUIAuthenticator webauthn =
            new WebAuthnConditionalUIAuthenticator(
                context.getSession(),
                ctx -> ctx.form()
                    .setAttribute("login", new LoginBean(null))
                    .createForm("redirector-form.ftl")
            );

        var form = context.form()
            .setAttribute("login", new LoginBean(null));

        if (webauthn.isPasskeysEnabled()) {
            webauthn.fillContextForm(context);
        }

        context.challenge(
            form.createForm("redirector-form.ftl")
        );
    }

    @Override
    public boolean configuredFor(KeycloakSession arg0, RealmModel arg1, UserModel arg2) {
        return true;
    }

    @Override
    public boolean requiresUser() {
        return false;
    }

    @Override
    public void setRequiredActions(KeycloakSession arg0, RealmModel arg1, UserModel arg2) {
    }


}