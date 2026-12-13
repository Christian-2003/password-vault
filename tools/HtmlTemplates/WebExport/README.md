# HTML Templates - WebExport
This directory contains the HTML templates used for the HTML export feature of Password Vault.

The template consists of a single HTML file (`[template.html](./template.html)`).
In order to use this template, some information needs to be appended to the document.

### Table Of Contents
* [1 String Resources](#1-string-resources)
* [2 Accounts information](#2-accounts-information)
* [3 Full Example](#3-full-example)

<br/>

## 1 String Resources
Localized string resources need to be appended to the HTML document in JSON format.

### JSON format:
```js
const resources = {
	textCopiedSuccessfully: '...',
	createdWith: '...',
	passwordVaultName: '...',
	documentInformation: '...',
	exportTitle: '...',
	informationDialogTitle: '...',
	informationDialogEncryptionTitle: '...',
	informationDialogEncryptionText: '...',
	informationDialogMetadata: '...',
	informationDialogMetadataCreatedLabel: '...',
	informationDialogMetadataCreatedContent: '...',
	informationDialogMetadataDeviceLabel: '...',
	informationDialogMetadataDeviceContent: '...',
	informationDialogMetadataVersionLabel: '...',
	informationDialogMetadataVersionContent: '...'
}
```

### JSON Attributes
The following resources are required:
Name | Description | Is Localized | Example Value
--- | --- | --- | ---
`textCopiedSuccessfully` | Whether a text was copied successfully | Yes | "Text" | "Text copied successfully"
`createdWith` | Footer label showing which app was used to create the export | Yes | "This document was created with"
`passwordVaultName` | Name of Password Vault | Yes | "Password Vault"
`documentInformation` | Footer button to show content information doalog | Yes | "Document Information"
`exportTitle` | Header title | Yes | "Password Vault Export"
`informationDialogTitle` | Title for the document info dialog | Yes | "Document Information"
`informationDialogEncryptionTitle` | Encryption-section header in document info dialog | Yes | "Encryption"
`informationDialogEncryptionText` | Encryption-section content in document info dialog | Yes | "The contents of this file are not encrypted!"
`informationDialogMetadata` | Metadata-section header in document info dialog | Yes | "Metadata"
`informationDialogMetadataCreatedLabel` | Metadata-section label for date at which export was created | Yes | "Created At"
`informationDialogMetadataCreatedContent` | **Formatted** date of the export (e.g. "09/25/2026", "25.09.2026", "2026-05-09", ...) | No | "25.09.2026"
`informationDialogMetadataDeviceLabel` | Metadata-section label for device on which export was created | Yes | "Created on device"
`informationDialogMetadataDeviceContent` | Device name on which the content was exported | No | "Galaxy S22 Ultra of John Doe"
`informationDialogMetadataVersionLabel` | Metdata-section label for Password Vault version with which export was created | Yes | "Password Vault Version"
`informationDialogMetadataVersionContent` | Metdata-section content for Password Vault version with which export was created | No | "3.8.0"

### Example
```js
const resources = {
	textCopiedSuccessfully: 'Text copied successfully',
	createdWith: 'This document was created with',
	passwordVaultName: 'Password Vault',
	documentInformation: 'Document Information',
	exportTitle: 'Password Vault Export',
	informationDialogTitle: 'Document Information',
	informationDialogEncryptionTitle: 'Encryption',
	informationDialogEncryptionText: 'The contents of this file are not encrypted!',
	informationDialogMetadata: 'Metadata',
	informationDialogMetadataCreatedLabel: 'CreatedAt',
	informationDialogMetadataCreatedContent: '25.09.2026',
	informationDialogMetadataDeviceLabel: 'Created on device',
	informationDialogMetadataDeviceContent: 'Galaxy S22 Ultra of John Doe',
	informationDialogMetadataVersionLabel: 'Password Vault Version',
	informationDialogMetadataVersionContent: 'v3.8.0',
}
```

<br/>

## 2 Accounts information
Accounts information needs to be added to the HTML document as well.
Each account that gets exported needs to be added to a list in JSON format.

### JSON format:
```js
const accounts = [
	{
		name: '...',
		description: '...',
		icon: '...',
		tags: [ '...', '...', '...' ],
		details: [
			{
				name: '...',
				content: '...',
				isObfuscated: false
			}
		]
	}
]
```

### JSON Attributes
Each account has the following attributes:
Name | Description | Example Value
--- | --- | ---
`name` | Display name of the account | "My first account"
`description` | Displayed description of the account | "This is my first account"
`icon` | Content URI of the account icon. If no icon is available, this can be `null`. | "data:image/jpeg;base64,/9j/4AAQSkZ..."
`tags` | List of tags names | .
`details`| List of details | .

Each detail has the following attributes:
Name | Description | Example Value
--- | --- | ---
`name` | Display name / label of the detail | "E-Mail address"
`content` | Content of the detail | "my.mail@example.com"
`isObfuscated` | Either `true` or `false` indicating whether the detail content should be obfuscated | false

### Example
```js
const accounts = [
	{
		name: 'My first account',
		description: 'This is my first account',
		icon: 'data:image/jpeg;base64,/9j/4AAQSkZ...',
		tags: [ 'Private', 'Work', 'Important' ],
		details: [
			{
				name: 'E-Mail address',
				content: 'my.mail@example.com',
				isObfuscated: false
			},
			{
				name: 'PIN Code',
				content: '1234',
				isObfuscated: true
			}
		]
	},
	//Additional accounts here...
]
```

<br/>

## 3 Full Example
The following shows a full example of how to use the HTML template:
```html
<!DOCTYPE html>
<html>
	<head>
		<!-- Head provided by template... -->
	</head>
	<body>
		<!-- Body provided by template... -->
	</body>
</html>

<!--
Add 'resources' and 'accounts' in <script> tags to
the end of the document behind the closing </html>:
-->
<script>
const resources = {
	textCopiedSuccessfully: 'Text copied successfully',
	createdWith: 'This document was created with',
	passwordVaultName: 'Password Vault',
	documentInformation: 'Document Information',
	exportTitle: 'Password Vault Export',
	informationDialogTitle: 'Document Information',
	informationDialogEncryptionTitle: 'Encryption',
	informationDialogEncryptionText: 'The contents of this file are not encrypted!',
	informationDialogMetadata: 'Metadata',
	informationDialogMetadataCreatedLabel: 'CreatedAt',
	informationDialogMetadataCreatedContent: '25.09.2026',
	informationDialogMetadataDeviceLabel: 'Created on device',
	informationDialogMetadataDeviceContent: 'Galaxy S22 Ultra of John Doe',
	informationDialogMetadataVersionLabel: 'Password Vault Version',
	informationDialogMetadataVersionContent: 'v3.8.0',
}
const accounts = [
	{
		name: 'My first account',
		description: 'This is my first account',
		icon: 'data:image/jpeg;base64,/9j/4AAQSkZ...',
		tags: [ 'Private', 'Work', 'Important' ],
		details: [
			{
				name: 'E-Mail address',
				content: 'my.mail@example.com',
				isObfuscated: false
			},
			{
				name: 'PIN Code',
				content: '1234',
				isObfuscated: true
			}
		]
	},
	{
		name: 'My second account',
		description: 'This is my second account',
		icon: 'data:image/jpeg;base64,/9j/BBQ456As...',
		tags: [ ],
		details: [
			{
				name: 'E-Mail address',
				content: 'my.mail@example.com',
				isObfuscated: false
			}
		]
	}
]
</script>
```

<br/>

***

2026-12-13  
&copy; Christian-2003
