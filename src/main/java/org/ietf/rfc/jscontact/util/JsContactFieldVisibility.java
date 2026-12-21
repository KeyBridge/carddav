/*
 * Copyright 2026 Key Bridge.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 */
package org.ietf.rfc.jscontact.util;

import jakarta.json.bind.config.PropertyVisibilityStrategy;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * JSON-B visibility that reads and writes fields, not allocating getters.
 * <p>
 * Map and list getters on JSContact types assign an empty collection when the
 * field is null. Serializing through those getters mutates the graph and emits
 * empty JSON objects the RFC omits. Field access leaves unset properties null
 * and off the wire.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class JsContactFieldVisibility implements PropertyVisibilityStrategy {

  /**
   * {@inheritDoc}
   */
  @Override
  public boolean isVisible(Field field) {
    return true;
  }

  /**
   * {@inheritDoc} Getters allocate empty maps; keep them off JSON-B.
   */
  @Override
  public boolean isVisible(Method method) {
    return false;
  }
}
