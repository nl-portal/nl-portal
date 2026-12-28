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
import { fireEvent, render, screen } from "@testing-library/react";
import { LocalizationProvider } from "@nl-portal/nl-portal-localization";
import { describe, expect, it, vi } from "vitest";
import Form from "../../components/Form";
import { nlPortalButton } from "../../components/formio/FormIoButtonTemplate";
import { nlPortalDataGrid } from "../../components/formio/FormIoDataGridTemplate";

const toElement = (html: string) => {
  const container = document.createElement("div");
  container.innerHTML = html;
  return container;
};

describe("Form buttons", () => {
  it("renders a primary submit and a secondary cancel button", () => {
    render(
      <LocalizationProvider>
        <Form onCancel={vi.fn()} />
      </LocalizationProvider>,
    );

    const [submit, cancel] = screen.getAllByRole("button");
    expect(submit.className).toContain("nl-button--primary");
    expect(cancel.className).toContain("nl-button--secondary");
  });

  it("does not submit while loading", () => {
    const onSubmit = vi.fn((event) => event.preventDefault());
    render(
      <LocalizationProvider>
        <Form loading onSubmit={onSubmit} />
      </LocalizationProvider>,
    );

    const submit = screen.getByRole("button") as HTMLButtonElement;
    fireEvent.click(submit);
    expect(submit.disabled).toBe(true);
    expect(onSubmit).not.toHaveBeenCalled();
  });
});

describe("Form.io buttons", () => {
  const t = (value: string) => value;

  it("uses the NL Design System button classes", () => {
    const render = (disabled: boolean) =>
      toElement(
        nlPortalButton.form({ component: { label: "Verstuur" }, disabled, t }),
      ).querySelector("button")!;

    expect(render(false).className).toBe("nl-button nl-button--primary");
    expect(render(true).className).toContain("nl-button--disabled");
    expect(render(true).disabled).toBe(true);
  });

  it("styles the data grid add and remove buttons", () => {
    const grid = toElement(
      nlPortalDataGrid.form({
        component: {},
        columns: [],
        rows: [{}],
        datagridKey: "grid",
        hasAddButton: true,
        hasBottomSubmit: true,
        hasRemoveButtons: true,
        t,
      }),
    );

    expect(grid.querySelector(".addRow")!.className).toContain(
      "nl-button--primary",
    );
    expect(grid.querySelector(".removeRow")!.className).toContain(
      "nl-button--negative",
    );
  });
});
