package com.oms.domain.enums;

import java.util.EnumSet;
import java.util.Set;

/**
 * Represents the lifecycle states of an order.
 * <p>
 * Each status defines its allowed transitions, enforcing the state machine
 * at the domain level. This prevents invalid state transitions regardless
 * of where the transition is attempted.
 */
public enum OrderStatus {

    DRAFT {
        @Override
        public Set<OrderStatus> getAllowedTransitions() {
            return EnumSet.of(SUBMITTED);
        }
    },

    SUBMITTED {
        @Override
        public Set<OrderStatus> getAllowedTransitions() {
            return EnumSet.of(COMPLETED, REJECTED, RETURNED_FOR_CHANGES, EXPIRED);
        }
    },

    COMPLETED {
        @Override
        public Set<OrderStatus> getAllowedTransitions() {
            return EnumSet.noneOf(OrderStatus.class); // Terminal state
        }
    },

    REJECTED {
        @Override
        public Set<OrderStatus> getAllowedTransitions() {
            return EnumSet.noneOf(OrderStatus.class); // Terminal state
        }
    },

    RETURNED_FOR_CHANGES {
        @Override
        public Set<OrderStatus> getAllowedTransitions() {
            return EnumSet.of(DRAFT);
        }
    },

    EXPIRED {
        @Override
        public Set<OrderStatus> getAllowedTransitions() {
            return EnumSet.noneOf(OrderStatus.class); // Terminal state
        }
    };

    /**
     * Returns the set of statuses this status can transition to.
     *
     * @return allowed target statuses
     */
    public abstract Set<OrderStatus> getAllowedTransitions();

    /**
     * Checks whether a transition from this status to the target is valid.
     *
     * @param target the desired next status
     * @return true if the transition is permitted
     */
    public boolean canTransitionTo(OrderStatus target) {
        return getAllowedTransitions().contains(target);
    }

    /**
     * Returns true if this is a terminal (final) state.
     */
    public boolean isTerminal() {
        return getAllowedTransitions().isEmpty();
    }

    /**
     * Returns true if the order is in an editable state.
     */
    public boolean isEditable() {
        return this == DRAFT;
    }

    /**
     * Returns true if this status counts as "active" for duplicate item checks.
     * Only SUBMITTED orders block duplicate item names.
     */
    public boolean isActiveForDuplicateCheck() {
        return this == SUBMITTED;
    }
}
