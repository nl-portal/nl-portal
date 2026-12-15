/*
 * Copyright 2015-2026 Den Haag, Ritense, the Netherlands.
 *
 * Licensed under EUPL, Version 1.2 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" basis,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
import { describe, expect, it } from "vitest";
import { toBoolean, toNumber } from "./parse-config";

describe("toNumber", () => {
  it("parses numbers, including 0", () => {
    expect(toNumber("15")).toBe(15);
    expect(toNumber("0.5")).toBe(0.5);
    expect(toNumber("0")).toBe(0);
  });

  it("returns undefined for empty or invalid values", () => {
    expect(toNumber(undefined)).toBeUndefined();
    expect(toNumber("")).toBeUndefined();
    expect(toNumber("abc")).toBeUndefined();
  });
});

describe("toBoolean", () => {
  it("parses true and false", () => {
    expect(toBoolean("true")).toBe(true);
    expect(toBoolean("false")).toBe(false);
  });

  it("returns undefined for empty or invalid values", () => {
    expect(toBoolean(undefined)).toBeUndefined();
    expect(toBoolean("")).toBeUndefined();
    expect(toBoolean("yes")).toBeUndefined();
  });
});
