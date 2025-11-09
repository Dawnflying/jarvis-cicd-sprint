import { create } from 'zustand';

import { Iteration } from '@/types/iteration';

interface IterationState {
  iterations: Iteration[];
  setIterations: (iterations: Iteration[]) => void;
  selectedIteration?: Iteration;
  setSelectedIteration: (iteration?: Iteration) => void;
}

export const useIterationStore = create<IterationState>((set) => ({
  iterations: [],
  selectedIteration: undefined,
  setIterations: (iterations) => set({ iterations }),
  setSelectedIteration: (selectedIteration) => set({ selectedIteration }),
}));
