# ParkCamera.ai

Project guidance for Codex. Adapted from the ideas in
[multica-ai/andrej-karpathy-skills](https://github.com/multica-ai/andrej-karpathy-skills),
inspired by Andrej Karpathy's observations about AI coding.

## Working approach

1. Identify the outcome and any assumptions that could change it. Ask about material ambiguities before committing to a design.
2. Choose the smallest implementation that meets the current goal. Add dependencies or services only when a concrete requirement justifies them.
3. Keep edits focused. Preserve unrelated user changes and follow existing project conventions.
4. Define a check for each intended behavior. Reproduce bugs before fixing them, run relevant tests afterward and report anything unverified.

## First milestone

Use fictional events for the laptop prototype. Keep the public preview clearly labeled. Never commit real plate data, camera credentials or resident records.

When implementing the visit logic, test these examples:

- A 6:12 PM entry and 8:47 PM exit on the same date yield 155 minutes. A later correction must preserve the original entry.
- Repeated readings for the same arrival do not open a second visit.
- An unknown plate can belong to a visitor. A missing or unreadable plate triggers a review request. Neither alone establishes a violation.
- A missing exit leaves the visit unresolved. Never invent a departure time.
