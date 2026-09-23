# iTantra – Indian Multilingual TTS & STT Aided Neural Transceiver

> **Smart India Hackathon 2026 — Problem Statement ID: 26173**  
> **Problem Statement:** iTantra - Indian Multilingual TTS & STT Aided Neural Transceiver Radio Access for low bitrate links  
> **Theme:** Smart Automation  
> **Category:** Software  
> **Team:** Infinite Loops

## Table of Contents

- [Overview](#overview)
- [Problem Statement](#problem-statement)
- [Objectives](#objectives)
- [Proposed Solution](#proposed-solution)
- [How iTantra Works](#how-itantra-works)
- [System Architecture](#system-architecture)
- [Core Components](#core-components)
- [Communication Pipeline](#communication-pipeline)
- [Key Innovations](#key-innovations)
- [Technology Stack](#technology-stack)
- [Offline and P2P Communication](#offline-and-p2p-communication)
- [Low-Bitrate Semantic Communication](#low-bitrate-semantic-communication)
- [Critical Entity Protection](#critical-entity-protection)
- [Reliability and Recovery](#reliability-and-recovery)
- [Security and Privacy](#security-and-privacy)
- [Adaptive Edge Intelligence](#adaptive-edge-intelligence)
- [Multilingual Support](#multilingual-support)
- [Device and Deployment Considerations](#device-and-deployment-considerations)
- [Use Cases](#use-cases)
- [Feasibility](#feasibility)
- [Challenges and Mitigations](#challenges-and-mitigations)
- [Expected Impact](#expected-impact)
- [Project Structure](#project-structure)
- [Prototype Status](#prototype-status)
- [Setup](#setup)
- [Running the Application](#running-the-application)
- [Configuration](#configuration)
- [Performance Targets](#performance-targets)
- [Future Improvements](#future-improvements)
- [Research Basis](#research-basis)
- [Limitations](#limitations)
- [Team](#team)
- [License](#license)

---

## Overview

**iTantra** is an offline-first, multilingual voice communication concept designed for communication over **low-bandwidth, noisy, unreliable, or disconnected environments**.

Instead of continuously transmitting raw speech audio, iTantra converts spoken language into a compact, language-neutral **semantic representation**. The semantic information is transmitted between nearby devices using a peer-to-peer (P2P) link. The receiver reconstructs the intended meaning and generates speech in the target language.

The project is designed around:

- Offline multilingual voice communication
- On-device AI processing
- Low-bitrate semantic communication
- Wi-Fi Direct / Bluetooth P2P connectivity
- Noise and packet-loss resilience
- Critical information protection
- Privacy-preserving local processing
- Operation on low/mid-range Android devices

The SIH presentation describes the proposed system as a secure offline two-device voice translation system capable of recovering meaning under noise and packet loss.

---

## Problem Statement

### SIH Problem Statement ID

**26173**

### Title

**iTantra - Indian Multilingual TTS & STT Aided Neural Transceiver Radio Access for low bitrate links**

The core problem is enabling useful multilingual voice communication when conventional communication systems cannot depend on continuous internet access or high-bandwidth audio transmission.

Traditional voice communication sends large amounts of raw audio data. This can become inefficient when the communication channel has:

- Low available bandwidth
- Packet loss
- Noise
- Intermittent connectivity
- No internet access
- Limited device CPU/RAM
- Battery constraints

iTantra addresses this by transmitting **meaning rather than raw continuous audio**.

---

## Objectives

The project objectives are:

1. Provide real-time multilingual voice communication without internet.
2. Run AI processing on low/mid-range Android devices.
3. Transmit compact semantic information instead of raw audio.
4. Maintain communication under low-bandwidth, noisy, and unreliable links.
5. Support peer-to-peer communication between nearby devices.
6. Provide offline speech recognition and speech synthesis.
7. Preserve safety-critical information accurately.
8. Adapt AI processing according to available device resources.

---

## Proposed Solution

The proposed iTantra pipeline is:

```text
User Speech
    |
    v
Audio Capture
    |
    v
Noise Reduction + VAD
    |
    v
Offline Speech Recognition
    |
    v
Language Identification
    |
    v
Semantic NLU
    |
    v
Critical Entity Protection
    |
    v
Compact Semantic Encoding
    |
    v
Low-Bitrate P2P Transmission
    |
    v
Demux + Decryption
    |
    v
Semantic Recovery
    |
    v
Target-Language Text
    |
    v
Offline TTS
    |
    v
Receiver Speaker
```

The architecture is intended to avoid cloud dependency and keep speech processing and communication local.

---

# How iTantra Works

## 1. Voice Input

The sender speaks into an Android device.

The device captures the speech using Android audio APIs.

## 2. Voice Activity Detection

A Voice Activity Detection (VAD) component identifies speech segments and separates speech from silence/background audio.

The proposed technical approach identifies **Silero VAD** for this stage.

## 3. Noise Reduction

Noise reduction is applied to improve speech processing in noisy environments.

## 4. Offline Automatic Speech Recognition

The sender device performs speech recognition locally.

The SIH presentation identifies:

- Sherpa-ONNX
- Zipformer

as part of the proposed offline ASR approach.

The system converts speech into text without requiring cloud speech APIs.

## 5. Language Identification

The system identifies the source language so that subsequent multilingual processing can be applied appropriately.

## 6. Semantic Understanding

Instead of treating the recognized text as ordinary text to be transmitted directly, the system extracts a compact semantic representation.

The purpose is to preserve the intended meaning while reducing the amount of information that needs to cross the communication link.

## 7. Critical Entity Protection

Safety-critical entities are protected so that important information is not lost during semantic compression or unreliable transmission.

Examples of information that can require special protection include:

- Names
- Locations
- Numbers
- Emergency information
- Important entities

The SIH proposal specifically identifies **critical entity protection** as one of its key innovations.

## 8. Semantic Encoding

The semantic representation is encoded into a compact packet suitable for low-bitrate transmission.

The proposed stack identifies:

- CBOR
- mBERT-tiny
- JSCC

for semantic communication.

## 9. P2P Transmission

The encoded information is sent directly from the sender device to the receiver device using:

- Wi-Fi Direct
- Bluetooth

The system is therefore designed for local device-to-device communication.

## 10. Receiver Processing

The receiver receives the transmitted packets and performs:

- Demultiplexing
- Decryption
- Semantic recovery
- Text normalization

## 11. Translation / Target Language Reconstruction

The recovered semantic information is reconstructed into the target language.

The receiver can therefore produce speech in a language different from the sender's language.

## 12. Offline Text-to-Speech

The target-language text is converted into speech locally.

The proposed TTS technologies include:

- VITS
- Piper

The generated speech is played through the receiver's speaker.

---

# System Architecture

```text
                    SENDER DEVICE
                 ┌──────────────────┐
                 │   Microphone     │
                 └────────┬─────────┘
                          │
                          v
                 ┌──────────────────┐
                 │ Audio Capture    │
                 │ + Noise Removal  │
                 └────────┬─────────┘
                          │
                          v
                 ┌──────────────────┐
                 │ Silero VAD       │
                 └────────┬─────────┘
                          │
                          v
                 ┌──────────────────┐
                 │ Offline ASR      │
                 │ Sherpa-ONNX      │
                 │ / Zipformer      │
                 └────────┬─────────┘
                          │
                          v
                 ┌──────────────────┐
                 │ Language ID      │
                 └────────┬─────────┘
                          │
                          v
                 ┌──────────────────┐
                 │ Semantic NLU     │
                 └────────┬─────────┘
                          │
                          v
                 ┌──────────────────┐
                 │ Critical Entity  │
                 │ Protection       │
                 └────────┬─────────┘
                          │
                          v
                 ┌──────────────────┐
                 │ Semantic Encoder │
                 │ CBOR / JSCC      │
                 └────────┬─────────┘
                          │
                          │ Low-Bitrate
                          │ P2P Link
                          │
              ┌───────────┴───────────┐
              │ Wi-Fi Direct / BT     │
              └───────────┬───────────┘
                          │
                          v
                 RECEIVER DEVICE
                 ┌──────────────────┐
                 │ Demux + Decrypt  │
                 └────────┬─────────┘
                          │
                          v
                 ┌──────────────────┐
                 │ Semantic Recovery│
                 └────────┬─────────┘
                          │
                          v
                 ┌──────────────────┐
                 │ Text Normalizer  │
                 └────────┬─────────┘
                          │
                          v
                 ┌──────────────────┐
                 │ Offline TTS      │
                 │ VITS / Piper     │
                 └────────┬─────────┘
                          │
                          v
                    🔊 SPEAKER
```

---

# Core Components

## Audio Capture

Android's `AudioRecord` can be used to capture microphone input.

Responsibilities:

- Capture PCM audio
- Provide audio frames to the processing pipeline
- Support real-time processing

## Voice Activity Detection

**Silero VAD** is identified in the proposed stack.

Responsibilities:

- Detect speech
- Remove unnecessary silence
- Reduce unnecessary processing
- Help segment speech for streaming

## Speech Recognition

The proposed architecture uses offline ASR.

The SIH presentation identifies **Sherpa-ONNX / Zipformer** for offline speech recognition.

Responsibilities:

- Convert speech to text
- Work without cloud APIs
- Support multilingual communication

## Language Identification

The source language is identified before semantic processing.

## Semantic NLU

The semantic layer extracts the meaning of the utterance instead of requiring the raw audio to be transmitted.

## Critical Entity Protection

Critical information receives additional protection during semantic compression and transmission.

## Semantic Encoding

Compact representations are encoded for transmission.

The proposed technology stack includes:

- CBOR
- mBERT-tiny
- JSCC

## P2P Communication

The communication layer uses:

- Wi-Fi Direct
- Bluetooth

## Security

The proposed technical stack identifies:

- AES-128-GCM
- RS-FEC

for secure and resilient communication.

## Text-to-Speech

The receiver generates speech locally using the target language.

The proposed TTS technologies include:

- VITS
- Piper

---

# Communication Pipeline

A complete communication session can be represented as:

```text
Speech
  ↓
AudioRecord
  ↓
Noise Reduction
  ↓
Silero VAD
  ↓
Offline ASR
  ↓
Language ID
  ↓
Semantic NLU
  ↓
Critical Entity Protection
  ↓
Semantic Encoding
  ↓
JSCC / Low-Bitrate Encoding
  ↓
CBOR Packet
  ↓
AES-GCM Protection
  ↓
RS-FEC
  ↓
Wi-Fi Direct / Bluetooth
  ↓
Packet Reception
  ↓
Demultiplexing
  ↓
Decryption
  ↓
Error / Semantic Recovery
  ↓
Text Normalization
  ↓
Target Language Reconstruction
  ↓
Offline TTS
  ↓
Speaker
```

---

# Key Innovations

## 1. Low-Bitrate Communication

The system attempts to communicate **meaning instead of raw continuous audio**.

The SIH presentation gives a target semantic bitrate of:

**< 500 bps**

and compares this with a reference raw-audio bitrate of:

**256 kbps**

The exact achieved bitrate depends on the final implementation and communication conditions.

## 2. Critical Entity Protection

Important entities are explicitly protected so that semantic compression does not unintentionally remove information that is important for communication.

## 3. Offline-First Architecture

The proposed system does not depend on a cloud service for its core speech communication pipeline.

## 4. Adaptive Edge Intelligence

The workload can adapt according to:

- CPU availability
- RAM availability
- Battery availability

This is intended to make the system more practical on constrained Android devices.

## 5. Multilingual Communication

The system is designed for communication across multiple Indian languages.

The presentation states support for **10+ Indian languages**.

## 6. P2P Device Communication

The architecture uses direct device-to-device communication through:

- Wi-Fi Direct
- Bluetooth

---

# Offline and P2P Communication

A major design principle of iTantra is that the communication path should not require internet connectivity.

```text
Device A
   |
   | Wi-Fi Direct / Bluetooth
   |
   v
Device B
```

This allows the system to target environments where:

- Mobile internet is unavailable
- Network connectivity is intermittent
- Infrastructure is unavailable
- Bandwidth is limited

The SIH presentation identifies P2P connectivity and zero cloud dependency as important characteristics of the proposed solution.

---

# Low-Bitrate Semantic Communication

Conventional voice communication can transmit a continuous audio stream.

iTantra instead follows:

```text
Speech
   ↓
Meaning
   ↓
Compact Semantic Representation
   ↓
Transmission
   ↓
Meaning Reconstruction
   ↓
Speech
```

This changes the communication problem from:

> "How can we transmit all of the audio?"

to:

> "How can we preserve the intended meaning using a compact representation?"

The target described in the SIH presentation is a semantic bitrate of **less than 500 bps**.

This is a target/reference in the proposal rather than a guarantee for every sentence or network condition.

---

# Critical Entity Protection

Semantic compression can potentially remove information that appears less important to a general semantic representation.

However, certain information can be essential.

The system therefore includes a **Critical Entity Protection** stage.

Conceptually:

```text
Input Meaning
     |
     +---- Critical Entities
     |       |
     |       v
     |   Protected
     |
     +---- General Semantic Content
             |
             v
        Compressed
```

The combined representation is then transmitted.

The proposal specifically identifies entity protection and confidence checks as mitigation techniques for accuracy and privacy challenges.

---

# Reliability and Recovery

Wireless links can experience:

- Packet loss
- Noise
- Intermittent connectivity

The proposed system addresses these issues using mechanisms identified in the SIH presentation, including:

- Sequence IDs
- Retransmission
- Semantic recovery
- RS-FEC
- Confidence checks

The purpose is to allow the receiver to recover useful meaning even when the communication channel is imperfect.

---

# Security and Privacy

The architecture is designed around local processing and offline communication.

The proposed security stack includes:

**AES-128-GCM**

The system architecture also identifies an encryption/decryption stage at the receiver.

The privacy goal is to minimize dependence on cloud services and keep the communication path local.

Security should still be validated thoroughly during implementation, especially for:

- Key exchange
- Key storage
- Authentication
- Replay protection
- Device pairing
- Secure packet handling

---

# Adaptive Edge Intelligence

Mobile devices have different hardware capabilities.

For example:

```text
High Resources
      |
      v
More capable AI processing

Medium Resources
      |
      v
Balanced processing

Low Resources
      |
      v
Lightweight processing
```

The proposal describes adaptive computation based on:

- CPU
- RAM
- Battery availability

This allows the application architecture to adjust its processing workload instead of assuming every device has the same resources.

---

# Multilingual Support

The SIH presentation specifies support for **10+ Indian languages**.

The project is intended to bridge language gaps by allowing:

```text
Speaker
Tamil
  ↓
Offline Speech Recognition
  ↓
Semantic Representation
  ↓
P2P Transmission
  ↓
Target Language
  ↓
Offline TTS
  ↓
Listener
```

The presentation describes multilingual support as a way to enable more inclusive communication across diverse communities.

---

# Device and Deployment Considerations

The target platform is Android.

The proposed mobile stack includes:

- Kotlin
- AudioRecord
- ONNX Runtime
- Sherpa-ONNX
- Silero VAD
- Wi-Fi Direct
- Bluetooth

The system is intended to operate on low/mid-range devices.

Important deployment considerations include:

- Model size
- RAM consumption
- CPU utilization
- Battery consumption
- Startup time
- Inference latency
- Audio buffer size
- Network throughput
- Packet loss
- Thermal limitations

Model quantization and lightweight models are identified as approaches for constrained devices.

---

# Use Cases

The proposed system can be relevant to situations where local communication and low-bandwidth operation are important.

## Emergency Communication

The presentation identifies communication during emergencies and critical situations as an intended impact area.

## No-Network Environments

The system is designed for communication where internet connectivity is unavailable.

## Rural and Remote Areas

Local device-to-device communication can support communication where network infrastructure is limited.

## Multilingual Communication

Users speaking different Indian languages can communicate through the semantic translation pipeline.

## Tourists

The presentation identifies tourists as one of the groups that could benefit from multilingual communication.

## Vulnerable Groups

The presentation discusses safer and more inclusive access for women and vulnerable groups.

---

# Feasibility

The proposed architecture is based on technologies intended for edge and mobile deployment.

### P2P Connectivity

Wi-Fi Direct and Bluetooth enable direct device-to-device communication.

### Edge AI

Lightweight speech models can run locally on Android devices.

### Semantic Communication

Compact semantic packets reduce the amount of information intended to cross the communication link.

### Adaptive Computing

The processing workload can adapt to device resource availability.

---

# Challenges and Mitigations

| Challenge | Proposed Mitigation |
|---|---|
| Packet loss | Sequence IDs, retransmission, RS-FEC |
| Noisy channel | Noise reduction and semantic recovery |
| Intermittent connectivity | P2P communication and recovery mechanisms |
| Low CPU/RAM | Quantization and lightweight models |
| Battery constraints | Adaptive computation |
| Translation errors | Confidence checks and critical entity protection |
| Sensitive information | Offline processing and encryption |
| Android restrictions | Lightweight models and foreground service |

These challenges and mitigations are based on the technical feasibility section of the SIH proposal.

---

# Expected Impact

The proposal identifies the following benefits:

- Multilingual communication
- Inclusive access
- Reduced dependence on network infrastructure
- Communication in no-network environments
- Support for low-bitrate links
- Communication during emergencies and critical situations
- Bridging language gaps
- Support for rural and urban communities

The presentation specifically describes the system as intended to work on low-bitrate links and in no-network environments.

---

# Project Structure

A suggested implementation structure is:

```text
iTantra/
│
├── android/
│   ├── app/
│   ├── src/
│   └── ...
│
├── models/
│   ├── stt/
│   ├── tts/
│   ├── vad/
│   └── semantic/
│
├── communication/
│   ├── bluetooth/
│   ├── wifi_direct/
│   ├── packet/
│   ├── encryption/
│   └── fec/
│
├── speech/
│   ├── audio_capture/
│   ├── vad/
│   ├── noise_reduction/
│   ├── asr/
│   └── tts/
│
├── semantic/
│   ├── nlu/
│   ├── entity_protection/
│   ├── encoder/
│   └── recovery/
│
├── docs/
│   ├── architecture/
│   ├── research/
│   └── testing/
│
├── README.md
└── LICENSE
```

> The exact repository structure may differ from this suggested organization. Update this section to match the final implementation.

---

# Prototype Status

The SIH presentation states:

**75% of prototype completed**

The presentation describes the prototype around:

- Voice input
- Semantic encoding
- P2P transmission
- TTS output
- Offline multilingual processing
- Wi-Fi Direct / Bluetooth connectivity

The exact completion percentage should be updated as development progresses.

---

# Setup

## Requirements

The intended implementation requires an Android development environment.

Recommended project requirements should be documented according to the actual implementation, including:

- Android Studio
- Kotlin
- Android SDK
- Required Android permissions
- ONNX Runtime
- Speech models
- TTS models
- P2P communication support

## Model Files

Large model files should not normally be committed directly into Git unless the repository strategy explicitly supports them.

Instead, document:

1. Model name
2. Source
3. Version
4. Expected file location
5. Download procedure
6. Model format
7. Quantization type
8. Approximate size
9. Supported languages

---

# Running the Application

A typical development workflow is:

```text
1. Open project in Android Studio
2. Configure Android SDK
3. Add required model files
4. Build the application
5. Install on two Android devices
6. Enable required Bluetooth/Wi-Fi permissions
7. Pair/connect the devices
8. Start sender
9. Start receiver
10. Speak into sender
11. Observe reconstructed speech on receiver
```

The exact commands and configuration should be updated according to the final Android project.

---

# Configuration

Configuration may include:

```text
Source language
Target language
STT model
TTS model
VAD configuration
Audio sample rate
Audio buffer size
Semantic packet configuration
P2P transport
Encryption configuration
FEC configuration
```

Keep device-specific and secret values outside the repository.

---

# Performance Targets

The SIH presentation identifies the following reference targets/characteristics:

| Metric | Target / Reference |
|---|---|
| Semantic bitrate | < 500 bps |
| Raw audio reference | 256 kbps |
| Cloud dependency | 0 |
| P2P communication | Supported |
| Indian language scope | 10+ languages |
| Target platform | Android |
| Communication | Wi-Fi Direct / Bluetooth |

These are project targets or proposal references. Actual measured performance should be reported separately using reproducible tests.

Recommended measurements include:

- End-to-end latency
- ASR accuracy
- Translation quality
- TTS latency
- Semantic bitrate
- Packet loss tolerance
- CPU utilization
- RAM usage
- Battery consumption
- Model size

---

# Testing

The system should be tested under different communication conditions.

## Functional Testing

Test:

- Speech capture
- VAD
- ASR
- Language identification
- Semantic encoding
- Transmission
- Reception
- Semantic recovery
- TTS

## Network Testing

Test under:

- Good connection
- Low bandwidth
- Packet loss
- Intermittent connectivity
- High noise

## Device Testing

Test on:

- Low-end Android device
- Mid-range Android device
- Different Android versions
- Different CPU/RAM configurations

## Language Testing

Test supported language pairs independently.

## Emergency/Critical Entity Testing

Verify that critical entities remain unchanged or correctly reconstructed after:

- Semantic compression
- Packet loss
- Noise
- Translation
- Recovery

---

# Future Improvements

Potential future improvements include:

- More Indian languages
- Improved semantic compression
- Better packet-loss recovery
- More efficient quantized models
- Better noise robustness
- Improved language identification
- More efficient device pairing
- Better adaptive inference
- More extensive security validation
- Hardware/embedded deployment
- More comprehensive benchmarking

---

# Research Basis

The SIH presentation references research and open-source work related to:

- On-device ASR
- Model optimization
- Indian-language speech and translation
- IndicTrans2
- Vosk
- Whisper
- Local P2P communication
- VoicePing
- Quantization
- Pruning
- Mobile/edge deployment

The presentation's research section describes these sources as supporting the feasibility of on-device speech recognition, translation, speech synthesis, and local communication.

When adding individual papers or external links to this README, record the exact citation and URL used by the implementation/research team.

---

# Limitations

The following limitations should be considered:

1. Actual semantic bitrate depends on the sentence content and encoding strategy.
2. Speech recognition accuracy can vary with noise, accents, microphones, and languages.
3. Translation quality can vary between language pairs.
4. TTS quality depends on the selected model and device.
5. Bluetooth and Wi-Fi Direct performance depends on device hardware and environment.
6. Packet loss and intermittent connectivity can affect communication quality.
7. On-device AI processing consumes CPU, RAM, storage, and battery.
8. Security depends on correct implementation of authentication, key management, encryption, and secure pairing.
9. The stated prototype completion percentage represents the status described in the SIH presentation and should be updated as development continues.

---

# Project Vision

iTantra aims to demonstrate that multilingual voice communication does not always need to depend on:

- Continuous internet access
- Cloud speech APIs
- High-bandwidth raw audio

Instead, the system explores a communication model based on:

```text
Understand
    ↓
Compress Meaning
    ↓
Transmit Meaning
    ↓
Recover Meaning
    ↓
Speak
```

This architecture is intended to make communication more practical for low-bandwidth and no-network environments while supporting multilingual communication on edge devices.

---

# Team

## Team Infinite Loops

**Smart India Hackathon 2026**

**Problem Statement ID:** 26173

**Problem Statement:** iTantra - Indian Multilingual TTS & STT Aided Neural Transceiver Radio Access for low bitrate links

---

# References

The project presentation identifies research areas and sources including:

- AI4Bharat — Indian language AI research
- IndicTrans2 — Indian language translation
- Whisper — speech recognition
- Vosk — local speech recognition
- VoicePing — P2P/walkie-talkie communication
- Research on model quantization and pruning
- Research on on-device speech recognition and edge AI

Add exact bibliographic entries and links here as the project team finalizes its research documentation.

---

# License

Add the project's selected open-source license here.

For example:

```text
MIT License
```

Do not claim a license until the project team has selected and added the corresponding license file.

---

## Disclaimer

This README documents the proposed iTantra architecture and the information presented in the Smart India Hackathon 2026 project presentation. Specific implementation details, model selections, measured performance, supported language pairs, and repository structure should be updated as the software implementation evolves.

