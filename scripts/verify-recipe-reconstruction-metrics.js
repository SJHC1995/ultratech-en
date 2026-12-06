#!/usr/bin/env node
"use strict";

const fs = require("fs");
const path = require("path");

const projectRoot = path.resolve(__dirname, "..");
const recipeRoots = [
  path.join(projectRoot, "src", "generated", "resources", "data", "ultratech", "recipes"),
  path.join(projectRoot, "src", "main", "resources", "data", "ultratech", "recipes")
];
const planPath = path.join(projectRoot, "docs", "ULTRATECH_FULL_RECIPE_RECONSTRUCTION_PLAN.md");

function listJsonFiles(directory) {
  if (!fs.existsSync(directory)) {
    return [];
  }
  return fs.readdirSync(directory, { withFileTypes: true })
    .flatMap((entry) => {
      const entryPath = path.join(directory, entry.name);
      return entry.isDirectory()
        ? listJsonFiles(entryPath)
        : entry.name.endsWith(".json") ? [entryPath] : [];
    });
}

function readJson(filePath) {
  return JSON.parse(fs.readFileSync(filePath, "utf8").replace(/^/, ""));
}

function itemId(value) {
  if (!value) {
    return null;
  }
  if (typeof value === "string") {
    return value;
  }
  return typeof value === "object" && typeof value.item === "string" ? value.item : null;
}

function recipeInputs(recipe) {
  const inputs = new Set();
  const visited = new Set();

  function visit(value) {
    if (!value || visited.has(value)) {
      return;
    }
    if (typeof value === "object") {
      visited.add(value);
    }
    if (Array.isArray(value)) {
      value.forEach(visit);
      return;
    }
    if (typeof value !== "object") {
      return;
    }

    const id = itemId(value);
    if (id) {
      inputs.add(id);
    }
    ["ingredient", "ingredients", "input", "inputs", "base", "addition"]
      .forEach((field) => visit(value[field]));
    if (value.key) {
      Object.values(value.key).forEach(visit);
    }
  }

  if (recipe.key) {
    Object.values(recipe.key).forEach(visit);
  }
  ["ingredients", "ingredient", "input", "inputs", "base", "addition"]
    .forEach((field) => visit(recipe[field]));
  return [...inputs];
}

function buildMetrics() {
  const activeRecipes = new Map();
  for (const root of recipeRoots) {
    for (const filePath of listJsonFiles(root)) {
      // Main resources deliberately override the matching generated recipe.
      activeRecipes.set(path.relative(root, filePath).replaceAll("\\", "/"), filePath);
    }
  }

  const records = [];
  for (const [relativePath, filePath] of activeRecipes) {
    const recipe = readJson(filePath);
    const result = itemId(recipe.result) || itemId(recipe.output) || itemId(recipe.results?.[0]);
    if (result) {
      records.push({ relativePath, result, inputs: recipeInputs(recipe) });
    }
  }

  const outputRecipes = new Map();
  for (const record of records) {
    if (!outputRecipes.has(record.result)) {
      outputRecipes.set(record.result, []);
    }
    outputRecipes.get(record.result).push(record);
  }

  const nodes = [...outputRecipes.keys()].filter((id) => id.startsWith("ultratech:"));
  const nodeSet = new Set(nodes);
  const dependencies = new Map();
  for (const node of nodes) {
    const inputs = new Set();
    for (const record of outputRecipes.get(node)) {
      for (const input of record.inputs) {
        if (nodeSet.has(input)) {
          inputs.add(input);
        }
      }
    }
    dependencies.set(node, [...inputs]);
  }

  let index = 0;
  const indices = new Map();
  const lowLinks = new Map();
  const stack = [];
  const onStack = new Set();
  const components = [];

  function visit(node) {
    indices.set(node, index);
    lowLinks.set(node, index);
    index++;
    stack.push(node);
    onStack.add(node);

    for (const dependency of dependencies.get(node) ?? []) {
      if (!indices.has(dependency)) {
        visit(dependency);
        lowLinks.set(node, Math.min(lowLinks.get(node), lowLinks.get(dependency)));
      } else if (onStack.has(dependency)) {
        lowLinks.set(node, Math.min(lowLinks.get(node), indices.get(dependency)));
      }
    }

    if (lowLinks.get(node) === indices.get(node)) {
      const component = [];
      let member;
      do {
        member = stack.pop();
        onStack.delete(member);
        component.push(member);
      } while (member !== node);
      components.push(component);
    }
  }

  nodes.forEach((node) => {
    if (!indices.has(node)) {
      visit(node);
    }
  });

  const componentIndex = new Map();
  components.forEach((component, componentId) => {
    component.forEach((node) => componentIndex.set(node, componentId));
  });
  const componentDependencies = components.map(() => new Set());
  for (const [node, dependenciesForNode] of dependencies) {
    for (const dependency of dependenciesForNode) {
      const sourceComponent = componentIndex.get(node);
      const dependencyComponent = componentIndex.get(dependency);
      if (sourceComponent !== dependencyComponent) {
        componentDependencies[sourceComponent].add(dependencyComponent);
      }
    }
  }

  const depthMemo = new Map();
  function componentDepth(componentId) {
    if (depthMemo.has(componentId)) {
      return depthMemo.get(componentId);
    }
    let depth = 0;
    for (const dependencyComponent of componentDependencies[componentId]) {
      depth = Math.max(depth, componentDepth(dependencyComponent) + 1);
    }
    depthMemo.set(componentId, depth);
    return depth;
  }

  const depths = nodes.map((node) => componentDepth(componentIndex.get(node)));
  const sortedDepths = [...depths].sort((left, right) => left - right);
  const consumers = new Map();
  for (const dependenciesForNode of dependencies.values()) {
    for (const dependency of dependenciesForNode) {
      consumers.set(dependency, (consumers.get(dependency) ?? 0) + 1);
    }
  }
  const consumerCounts = [...consumers.values()];
  const multiSourceProducts = [...outputRecipes.values()]
    .filter((recipes) => recipes.length >= 2).length;

  return {
    activeRecipeFiles: activeRecipes.size,
    recipesWithResult: records.length,
    ultraProductNodes: nodes.length,
    cyclicComponents: components.filter((component) => component.length > 1).length,
    averageDepth: Number((depths.reduce((sum, depth) => sum + depth, 0) / depths.length).toFixed(2)),
    medianDepth: sortedDepths[Math.floor(sortedDepths.length / 2)],
    maxDepth: Math.max(...depths),
    consumedIntermediates: consumerCounts.length,
    averageConsumers: Number((consumerCounts.reduce((sum, count) => sum + count, 0) / consumerCounts.length).toFixed(2)),
    singleConsumerIntermediates: consumerCounts.filter((count) => count === 1).length,
    multiSourceProducts,
    alternativeCoveragePercent: Number((multiSourceProducts / nodes.length * 100).toFixed(2))
  };
}

const expected = {
  activeRecipeFiles: 4230,
  recipesWithResult: 4087,
  ultraProductNodes: 3814,
  cyclicComponents: 76,
  averageDepth: 4.56,
  medianDepth: 2,
  maxDepth: 34,
  consumedIntermediates: 1152,
  averageConsumers: 5.07,
  singleConsumerIntermediates: 692,
  multiSourceProducts: 212,
  alternativeCoveragePercent: 5.56
};

const metrics = buildMetrics();
console.log(JSON.stringify(metrics, null, 2));

const failures = Object.entries(expected)
  .filter(([key, value]) => metrics[key] !== value)
  .map(([key, value]) => `${key} is ${metrics[key]}, expected ${value}.`);

if (!fs.existsSync(planPath)) {
  failures.push(`Missing reconstruction plan: ${planPath}`);
} else {
  const plan = fs.readFileSync(planPath, "utf8");
  const requiredMetrics = [
    "4,230",
    "4,087",
    "3,814",
    "76",
    "4.56",
    "1,152",
    "5.07",
    "692",
    "212",
    "5.56%"
  ];
  for (const metric of requiredMetrics) {
    if (!plan.includes(metric)) {
      failures.push(`Reconstruction plan is missing current metric ${metric}.`);
    }
  }
}

if (failures.length > 0) {
  failures.forEach((failure) => console.error(`ERROR: ${failure}`));
  process.exit(1);
}

console.log("PASS: recipe reconstruction metrics and report baseline are synchronized.");
