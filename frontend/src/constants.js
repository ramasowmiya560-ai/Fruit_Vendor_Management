// Shared values used by several pages

export const CATEGORIES = ["CITRUS", "TROPICAL", "BERRIES", "MELON", "SEASONAL", "OTHER"];

const CATEGORY_EMOJI = {
  CITRUS: "🍊", TROPICAL: "🥭", BERRIES: "🍓", MELON: "🍉", SEASONAL: "🍑", OTHER: "🍎",
};

// If the fruit name contains one of these words we show that emoji
const NAME_EMOJI = {
  apple: "🍎", banana: "🍌", orange: "🍊", mango: "🥭", grape: "🍇", strawberry: "🍓",
  watermelon: "🍉", pineapple: "🍍", lemon: "🍋", kiwi: "🥝", cherry: "🍒", peach: "🍑",
  pear: "🍐", coconut: "🥥", blueberry: "🫐", melon: "🍈", papaya: "🧡", guava: "🍐",
};

export function fruitEmoji(fruit) {
  const name = (fruit.name || "").toLowerCase();
  const key = Object.keys(NAME_EMOJI).find((k) => name.includes(k));
  return key ? NAME_EMOJI[key] : CATEGORY_EMOJI[fruit.category] || "🍎";
}

export const money = (n) => "₹" + Number(n || 0).toFixed(2);
export const kg = (n) => Number(n || 0).toFixed(2) + " kg";
