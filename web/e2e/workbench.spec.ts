import AxeBuilder from "@axe-core/playwright";
import { expect, test } from "@playwright/test";

test.describe("Keyboard workbench", () => {
  test("loads its heading and default keyboard preview", async ({ page }) => {
    await page.goto("/");

    await expect(page).toHaveTitle(/KeelType/);
    await expect(page.getByRole("heading", { name: /Workbench/ })).toBeVisible();
    await expect(page.getByRole("region", { name: "Phone keyboard preview" })).toBeVisible();
    await expect(page.locator('p[aria-live="polite"]')).toContainText("Your words, in your own rhythm.");
  });

  test("accepts synthetic key input and correction", async ({ page }) => {
    await page.goto("/");

    await page.getByRole("button", { name: "q", exact: true }).click();
    await page.getByRole("button", { name: "w", exact: true }).click();
    await expect(page.locator('p[aria-live="polite"]')).toHaveText("qw");

    await page.getByRole("button", { name: "Backspace" }).click();
    await expect(page.locator('p[aria-live="polite"]')).toHaveText("q");
  });

  test("switches layout, form factor and writing direction", async ({ page }) => {
    await page.goto("/");

    await page.getByLabel("Keyboard layout").selectOption("AZERTY");
    await page.getByLabel("Device preview").selectOption("Tablet");
    await page.getByLabel("Right-to-left preview").check();

    const preview = page.getByRole("region", { name: "Tablet keyboard preview" });
    await expect(preview).toHaveAttribute("dir", "rtl");
    await expect(page.getByText("TABLET / AZERTY")).toBeVisible();
  });

  test("renders the static keycap fallback without WebGL", async ({ page }) => {
    await page.addInitScript(() => {
      HTMLCanvasElement.prototype.getContext = (() => null) as typeof HTMLCanvasElement.prototype.getContext;
    });
    await page.goto("/");
    await expect(page.getByRole("img", { name: "Static monochrome keyboard keycap preview" })).toBeVisible();
  });

  test("navigates through every workbench section", async ({ page }) => {
    await page.goto("/");

    for (const section of ["Components", "Motion", "Tokens", "Keyboard"]) {
      await page.getByRole("tab", { name: section }).click();
      await expect(page.getByRole("tab", { name: section })).toHaveAttribute("aria-selected", "true");
    }
  });

  test("has no WCAG 2.1 A/AA or WCAG 2.2 A/AA axe violations", async ({ page }) => {
    await page.goto("/");

    const sections = ["Keyboard", "Components", "Motion", "Tokens"];
    for (const section of sections) {
      if (section !== "Keyboard") {
        await page.getByRole("tab", { name: section }).click();
      }

      const results = await new AxeBuilder({ page })
        .withTags(["wcag2a", "wcag2aa", "wcag21a", "wcag21aa", "wcag22aa"])
        .analyze();

      expect(
        results.violations.map(({ id, impact, description, nodes }) => ({
          id,
          impact,
          description,
          affected: nodes.map((node) => node.target),
        })),
        `Accessibility violations in the ${section} panel`,
      ).toEqual([]);
    }
  });
});
