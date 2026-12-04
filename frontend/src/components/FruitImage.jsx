import { useState } from "react";
import { fruitEmoji } from "../constants.js";

// Shows the fruit's image URL if it has one (and it loads), otherwise a big fruit emoji
export default function FruitImage({ fruit, size = "large" }) {
  const [failed, setFailed] = useState(false);

  if (fruit.imageUrl && !failed) {
    return <img className={`fruit-img ${size}`} src={fruit.imageUrl} alt={fruit.name} onError={() => setFailed(true)} />;
  }
  return <div className={`fruit-img emoji ${size}`}>{fruitEmoji(fruit)}</div>;
}
