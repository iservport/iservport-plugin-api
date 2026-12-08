package com.iservport.plugin.bankcharge.domain.enums;

/** Knowledge about a command, independent of financial state. No value authorizes automatic replay. */
public enum SubmissionDisposition {
    /** Proven no mutation request was dispatched. */
    NOT_SENT,
    /** Confirmed rejection of this command, not necessarily rejection of an existing charge. */
    REJECTED,
    /** Provider acknowledged the command; its business effect may still be pending. */
    ACCEPTED,
    /** Submission/effect is uncertain; recover or review, never blindly resubmit. */
    UNKNOWN
}
