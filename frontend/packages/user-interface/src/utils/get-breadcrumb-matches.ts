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
import type { UIMatch } from "react-router";

type BreadcrumbMatch = UIMatch<unknown, { label: string }>;

export const getBreadcrumbMatches = (matches: UIMatch[]) => {
  let previousPath: string | undefined;

  return matches.filter((match): match is BreadcrumbMatch => {
    const handle = match.handle as { label?: string } | undefined;
    if (!handle?.label) return false;

    // An index route can match its parent's path with a trailing slash.
    const path = match.pathname.replace(/\/+$/, "");
    if (path === previousPath) return false;

    previousPath = path;
    return true;
  });
};
