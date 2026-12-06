package com.halfsword.ultratech.content;

/**
 * Explicit terminal research roles. A magic integration node is a mandatory
 * mainline component at its assigned stage, while ARCHIVE nodes remain
 * informational and never advance progression by themselves.
 */
public enum ResearchKind {
    MAINLINE,
    KEY_BRANCH,
    MAGIC_INTEGRATION,
    ARCHIVE
}
