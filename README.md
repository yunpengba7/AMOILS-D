# [TITS] Multi-Objective Heterogeneous Fleet Vehicle Routing Problem: Formulation and Algorithm

This repository contains the code implementation of the paper "Multi-Objective Heterogeneous Fleet Vehicle Routing Problem: Formulation and Algorithm". In this paper, we propose an ILS-based metaheuristic algorithm called AMOILS/D for the Multi-Objective Heterogeneous Fleet Vehicle Routing Problem (MO-HFVRP). It decomposes the MO-HFVRP into a few single-objective subproblems, and then applies Iterated Local Search (ILS) and multi-objective optimization techniques to collaboratively solve them. AMOILS/D has three key components. The first is the resource allocation strategy that periodically selects subproblems to focus the search on promising regions. The other two are the adaptive perturbation degree control and the acceptance mechanism in ILS. They enable effective navigation of the decision space and balance convergence and diversity.

The implementation of this algorithm is in the JAVA language.

## Implementation

This project's structure is clear, and the code should be easy to read, understand, and run.

Please refer to our paper for testing settings.

## Further Improvement

We have verified the legality of the corresponding solutions for each problem. We will continue to strive to improve its clarity and welcome any minor errors in the code implementation.

If there are any issues in running or re-implementing the code, please contact the author, Yunpeng Ba, via email (bayp2024@mail.sustech.edu.cn) in a timely manner. 

## Citation

**If this repository is helpful for your research, please cite our paper:<br />**

```
@article{ba2025multi,
  title={Multi-Objective Heterogeneous Fleet Vehicle Routing Problem: Formulation and Algorithm},
  author={Ba, Yunpeng and Zheng, Ruihao and Wang, Zhenkun and Li, Genghui},
  journal={IEEE Transactions on Intelligent Transportation Systems},
  year={2025},
  publisher={IEEE}
}
```

## Acknowledgements

The code implementation of AMOILS/D is based on the code of [AILS](https://github.com/vinymax10/AILS-HVRP). Thank them for their implementations.

## Copyright (c) 2025 CIAM Group

**The code can only be used for non-commercial purposes. Please contact the authors if you want to use this code for business matters.**