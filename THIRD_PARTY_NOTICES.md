# ParkCamera.ai v2.0 dependency inventory

The root LICENSE applies only to covered first-party work. Keep the upstream
notices with their components. Version labels below come from the bundled
dashboard. The file hashes in SHA256SUMS identify this exact package.

| Component | File | Attribution and evidence |
| --- | --- | --- |
| [TensorFlow.js](https://github.com/tensorflow/tfjs) 4.22.0 | tf.js | Copyright 2024 Google LLC. Apache 2.0 header retained. |
| [COCO-SSD](https://github.com/tensorflow/tfjs-models/tree/master/coco-ssd) 2.2.3 | ssd.js | Copyright 2023 Google LLC. Apache 2.0 header retained. |
| SSD Lite MobileNet V2 | model.bin and graph in detect.js | Dashboard identifies the model. Exact checkpoint source and redistribution terms remain unverified. |
| [Tesseract.js-core](https://github.com/naptha/tesseract.js-core) 6.0.0 and [English tessdata_fast](https://github.com/tesseract-ocr/tessdata_fast) | ocr.js | Dashboard reports Apache 2.0. The worker bundles engine and language assets. Confirm embedded dependencies and data provenance separately. |
| QRCode for JavaScript | QRCode directory | Copyright (c) 2009 Kazuhiko Arase. MIT text in QRCode/MIT.txt. QRCode/LICENSE also contains the Apache 2.0 text. Both are preserved. |

The Apache 2.0 text is also in the dashboard under Model and licenses.
Node.js and its SQLite runtime are supplied by the operator.

## Before distributing outside the project

Trace the model weights and OCR binaries to exact upstream releases,
compare hashes, check bundled dependencies, and preserve applicable NOTICE
files, copyright statements and modification notices. Check any existing
repository licenses before merging. This inventory is not clearance for
redistribution.
