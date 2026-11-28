/*
 * Copyright 2013 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.google.jenkins.plugins.credentials.oauth;

import edu.umd.cs.findbugs.annotations.CheckForNull;
import edu.umd.cs.findbugs.annotations.NonNull;
import hudson.Extension;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Resolves provider-independent OAuth2 capabilities to Google OAuth2 scopes. */
@Extension
public final class GoogleCapabilityScopeResolver extends OAuth2CapabilityScopeResolver {

    private static final Map<OAuth2ScopeCapability, String> SCOPES =
            Map.of(OAuth2ScopeCapability.SMTP_AUTHENTICATE, "https://mail.google.com/");

    @Override
    public boolean isApplicable(@NonNull Class<? extends OAuth2Credentials<?>> credentialsType) {
        return GoogleOAuth2Credentials.class.isAssignableFrom(credentialsType);
    }

    @CheckForNull
    @Override
    public GoogleOAuth2ScopeRequirement resolveRequirement(@NonNull Collection<OAuth2ScopeCapability> capabilities) {
        Set<String> scopes = new HashSet<>();
        for (OAuth2ScopeCapability capability : capabilities) {
            String scope = SCOPES.get(capability);
            if (scope == null) {
                return null;
            }
            scopes.add(scope);
        }
        return new CapabilityScopeRequirement(scopes);
    }

    private static final class CapabilityScopeRequirement extends GoogleOAuth2ScopeRequirement {
        private final Set<String> scopes;

        private CapabilityScopeRequirement(Set<String> scopes) {
            this.scopes = Set.copyOf(scopes);
        }

        @Override
        public Collection<String> getScopes() {
            return scopes;
        }
    }
}
