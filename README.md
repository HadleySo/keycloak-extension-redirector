# Keycloak IdP Redirector 

 [![License: AGPL v3](https://img.shields.io/badge/License-AGPL_v3-blue.svg)](https://www.gnu.org/licenses/agpl-3.0)

Automatically redirect users to their linked Identity Provider (IdP) based on their username or email address.

Keycloak IdP Redirector is a Keycloak authentication extension that adds a username-based IdP discovery step to the browser authentication flow.

Instead of requiring users to select their Identity Provider manually, the extension looks up their account and redirects them to an eligible linked IdP.

### Features

1. **Username and email discovery**: Identify users using either their username or email address.
1. **Automatic IdP redirection**: Automatically redirect users to their first linked, enabled Identity Provider.
1. **Graceful fallback**: Users without an account or linked IdP continue to the next authentication execution.
1. **Passkey support**: Supports passkey authentication through Keycloak's conditional WebAuthn UI authenticator when passkeys are enabled.
1. **Username enumeration protection**: Unknown usernames follow the same authentication flow as users without linked IdPs. Username enumeration is prevented when subsequent executions are configured appropriately.



## Compatibility

|               | **v0.1.x**       | 
|---------------|------------------|
| **KC 26.6.x** |:white_check_mark:|  
| **KC 26.7.x** |:white_check_mark:|  
| **KC 26.8.x** |:white_check_mark:|  

:white_check_mark: - Compatible  
:ballot_box_with_check: - Not validated  

## Installation

1. Download the latest compatible release from the [releases page](https://github.com/HadleySo/keycloak-extension-redirector/releases)
2. Save the downloaded JAR file into the `providers/` directory inside Keycloak installation folder
3. Restart the Keycloak server


## License  

Keycloak IdP Redirector (keycloak-extension-redirector / com.hadleyso.keycloak.redirector) is distributed under [GNU Affero General Public License v3.0](https://www.gnu.org/licenses/agpl-3.0.txt). Copyright (c) 2026 Hadley So.

Portions of this codebase and extension is distributed under MIT License Copyright (c) 2021-2023 Sven-Torben Janus [sventorben/keycloak-home-idp-discovery](https://github.com/sventorben/keycloak-home-idp-discovery)
