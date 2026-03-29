module.exports = {
  content: [
    "./src/main/resources/templates/**/*.html",
    "./src/main/kotlin/**/*.kt"
  ],
  theme: {
    extend: {
      colors: {
        ink: "#182028",
        fog: "#f5f1e8",
        brass: "#a86f2d",
        moss: "#6d7a47",
        ember: "#b1462f"
      },
      fontFamily: {
        display: ["Georgia", "serif"],
        body: ["ui-sans-serif", "system-ui", "sans-serif"]
      },
      boxShadow: {
        card: "0 20px 60px rgba(24, 32, 40, 0.12)"
      }
    }
  },
  plugins: []
};
