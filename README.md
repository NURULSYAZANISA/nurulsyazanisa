# 1. Introduction

## 1.1 Project Background

GovE-Citizen is a digital government platform designed to provide various public services, including tax filing, business license renewals, and civil registration. The platform uses an Enterprise Java middleware architecture to process XML and JSON documents submitted by citizens.

Since the platform handles sensitive information such as citizen identity details and financial records, security is an essential requirement. Any vulnerability in the system could expose confidential information, allow unauthorized access, or disrupt government services.

This project focuses on identifying, analysing, and mitigating six security vulnerabilities in the GovE-Citizen platform. Secure programming techniques are proposed and implemented to improve the confidentiality, integrity, and availability of the system.

## 1.2 Project Objectives

The objectives of this project are:

1. To identify and analyse security vulnerabilities in the GovE-Citizen platform.
2. To understand the root causes and potential impacts of each vulnerability.
3. To implement secure programming techniques to mitigate the identified vulnerabilities.
4. To protect citizens' personal and confidential information.
5. To improve the overall security and reliability of the platform.

## 1.3 Project Scope

This project covers six technical security flaws involving XML processing, file handling, database security, access control, network communication, and sensitive information logging.

The project includes vulnerability analysis, exploitation scenarios, secure code implementation, and testing to demonstrate the effectiveness of the proposed security improvements.

# 2. Security Analysis

## 2.1 Overview of Identified Vulnerabilities

The GovE-Citizen platform contains six identified security vulnerabilities that could affect the confidentiality, integrity, and availability of the system.

| No. | Security Vulnerability | Description |
|---|---|---|
| 1 | XXE Injection in XML Forms | The XML parser allows external entity declarations, potentially exposing local system files. |
| 2 | Path Traversal in Document Download | User-supplied file paths are used without proper path validation, allowing unauthorized file access. |
| 3 | Blind SQL Injection in Citizen Status | User input is added to database queries without proper parameterization. |
| 4 | Privilege Escalation (BOLA) | Administrative endpoints fail to verify user roles before performing sensitive operations. |
| 5 | Plaintext HTTP and No TLS | Login credentials are transmitted through unencrypted HTTP connections. |
| 6 | Insecure PII Logging | Sensitive personal information, such as National ID numbers and income figures, is stored directly in log files. |

## 2.2 Security Risk Analysis

These vulnerabilities create several security risks to the GovE-Citizen platform.

**1. Confidentiality Risk**

Sensitive citizen information, including identity details, financial records, and system files, may be exposed to unauthorized individuals.

**2. Integrity Risk**

Attackers may manipulate database information or perform unauthorized administrative operations if the system does not enforce proper security controls.

**3. Availability Risk**

Certain attacks may disrupt system operations and affect citizens' ability to access public services.

**4. Unauthorized Access**

Weak access control and insufficient input validation may allow attackers to access resources or perform actions beyond their permissions.

## 2.3 Focus of Implementation

This project implements security improvements for the identified vulnerabilities. Each flaw requires an appropriate secure programming technique, such as secure XML parser configuration, path validation, parameterized SQL queries, server-side authorization, encrypted communication, and secure logging.

The following section explains the implementation and testing of Flaw 1: XXE Injection in XML Forms.

# 3. Flaw 1: XXE Injection in XML Forms

## 3.1 Vulnerability Description

XML External Entity (XXE) Injection is a security vulnerability that occurs when an XML parser processes external entity declarations from untrusted XML documents.

In the GovE-Citizen platform, the vulnerability affects the XML upload endpoint:

`POST /api/citizen/tax/xml-upload`

The XML parser uses default configurations that allow external entity declarations. An attacker can submit a malicious XML document containing an external entity that references local system files.

For example, an external entity may reference:

`file:///etc/passwd`

If the XML parser resolves the external entity, the contents of the referenced file may be exposed.

## 3.2 Root Cause

The main cause of this vulnerability is the insecure configuration of the XML parser.

The parser does not properly restrict:

- Document Type Definitions (DTD).
- External general entities.
- External parameter entities.
- External DTD and schema access.

As a result, untrusted XML input may cause the application to access files outside its intended processing scope.

## 3.3 Exploitation Scenario

An attacker can exploit this vulnerability by submitting a specially crafted XML document to the XML upload endpoint.

The attack process is as follows:

1. The attacker prepares a malicious XML document containing a DOCTYPE declaration.
2. The document defines an external entity that references a local file.
3. The attacker uploads the malicious XML document to the GovE-Citizen platform.
4. The vulnerable XML parser resolves the external entity.
5. The referenced file contents may be exposed through the application's processing response.

This can lead to unauthorized disclosure of sensitive system information.

## 3.4 Potential Impact

The potential impacts of XXE Injection include:

- **Sensitive File Disclosure:** Unauthorized access to local system files.
- **Information Leakage:** Exposure of internal system information.
- **Privacy Violation:** Risk of exposing confidential citizen information.
- **Further System Attacks:** Disclosed information may help attackers conduct additional attacks.

## 3.5 Secure Coding Implementation

To mitigate XXE Injection, a secure XML parser was implemented in Java using `DocumentBuilderFactory`.

The secure implementation applies several security configurations:

| Security Configuration | Purpose |
|---|---|
| `FEATURE_SECURE_PROCESSING` | Enables secure XML processing. |
| `disallow-doctype-decl` | Disables DOCTYPE declarations. |
| `external-general-entities = false` | Disables external general entities. |
| `external-parameter-entities = false` | Disables external parameter entities. |
| `ACCESS_EXTERNAL_DTD = ""` | Prevents external DTD access. |
| `ACCESS_EXTERNAL_SCHEMA = ""` | Prevents external schema access. |
| `setXIncludeAware(false)` | Disables XInclude processing. |
| `setExpandEntityReferences(false)` | Prevents entity reference expansion. |

Two Java implementations were prepared:

**1. VulnerableXMLParser.java**

This program uses the default XML parser configuration without the required XXE protections. It demonstrates how a malicious XML document can cause an external entity to be resolved.

**2. SecureXMLParser.java**

This program applies security configurations to disable DTD processing and external entity access. It prevents malicious XML documents from accessing external files.

## 3.6 Testing and Results

Four tests were conducted using Java to compare the vulnerable and secure XML parser implementations.

| Test | Input | Result |
|---|---|---|
| Test 1 | Vulnerable parser with normal XML | Normal XML processed successfully. |
| Test 2 | Vulnerable parser with malicious XML | External entity resolved and dummy file contents exposed. |
| Test 3 | Secure parser with malicious XML | Malicious XML rejected because DOCTYPE declarations are disabled. |
| Test 4 | Secure parser with normal XML | Normal XML processed successfully. |

A dummy test file named `xxe-secret.txt` was used during testing to demonstrate external file disclosure without accessing real confidential information.

The testing results confirmed that the vulnerable parser allowed external entity processing, while the secure parser successfully blocked the malicious XML document.

## 3.7 Conclusion

The XXE Injection vulnerability was successfully demonstrated using the vulnerable XML parser. The secure implementation mitigated the vulnerability by disabling DTD declarations and external entity processing.

Testing confirmed that malicious XML documents were rejected while normal XML documents continued to be processed successfully.

Therefore, applying secure XML parser configurations is an important measure to protect the GovE-Citizen platform against XXE Injection attacks.
