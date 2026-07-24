/** @type {import('tailwindcss').Config} */
module.exports = {
  content: ["./index.html", "./src/**/*.{ts,tsx}"],
  theme: {
    extend: {
      boxShadow: {
        card: "0 2px 6px 0 rgba(123,95,226,0.05)",
        "card-hover": "4px 8px 20px 0 rgba(123,95,226,0.07)",
      },
    },
  },
  plugins: [],
};
