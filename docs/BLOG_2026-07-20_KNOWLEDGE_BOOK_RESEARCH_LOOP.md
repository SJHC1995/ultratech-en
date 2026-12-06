# Development log: Connecting early exploration to industrial research

*2026-07-20 - Historical UltraTech development entry*

A large science-magic progression often breaks down for an ordinary reason: we
bring something home from a ruin, a fragment, a hand-operated workstation, or an
early machine, and have no idea whether it will matter later.

This update addressed a small but important question: **how should early
knowledge enter later industrial research?** Not through another disposable
quest reward, and not by silently turning fragments into a progress bar. The
answer was a physical knowledge book: something we could hold, read, and process.

## From fragments to a knowledge book

Previously, the wooden research table converted eight same-stage fragments
directly into random player knowledge. The data advanced, but the result was
invisible: we could not inspect it, share it, collect it, or send it to a factory.

The revised process combines eight same-stage fragments with a blank knowledge
book to produce a book on a specific topic. That topic may describe an early
machine or foundational materials, mechanics, logistics, or safety. It is a
tangible exploration reward, not an anonymous bundle of research points.

## Two uses, one research system

Reading the book adds its topic to the player's knowledge collection. The book
is not consumed, so it can remain a reference or collection item and can still
be scanned afterward.

Digitization is the other option. In the behavior recorded by this entry, the
scanner terminal consumes a knowledge book and credits research-compute cache
equal to 5% of the next mainline research cost.

That deliberately does not complete the research. Industrial progress still
requires a research terminal, a compute network, sufficient cache, and the
correct prerequisites. Exploration provides a useful head start without
replacing the factory that must power and supply the research system.

## Why scanning is separate from reading

A right-click that directly advanced research would blur two different actions:
learning what a book says and processing its information industrially. The
scanner keeps the distinction visible:

- Read to retain the knowledge.
- Scan to improve research efficiency.
- If the cache is full, use or expand it first instead of wasting a book.
- Stage-5-and-later research-data decoding retains its ruin/trade-data gates.

One terminal can process several information sources without collapsing early
books, deep-space data, and interstellar prerequisites into an unrestricted shortcut.

## Research UI should point somewhere

This entry also recorded a mainline-first default view, with filters for
currently available or all research. Later UI revisions may differ; consult the
current screen implementation rather than treating this historical default as
a permanent contract.

The underlying principle still matters: complexity is not the same as putting
every piece of information on screen at once. The reward should feel like
building a larger factory, not finding the one usable button among hundreds.

## Follow-up work proposed in this entry

1. Show each core facility's old bottleneck, first-start conditions, and ongoing
   constraints.
2. Use consistent progress language across research, scanning, and compute terminals.
3. Explain recovery from missing materials, missing energy, blocked outputs, and
   unstable processing.
4. Protect the loop with DataGen, recipe audits, language checks, and client regressions.

Exploration should not become obsolete when machines arrive. A page recovered
early should still have a visible place in the next research terminal.
