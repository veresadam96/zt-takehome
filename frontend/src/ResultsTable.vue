<script setup>
import { computed, onMounted, ref } from 'vue';
import TreeTable from 'primevue/treetable';
import Column from 'primevue/column';
import Select from 'primevue/select';
import axios from 'axios';
import { DatePicker, InputNumber, InputText, Skeleton } from 'primevue';

const loading = ref(true);
const results = ref([]);
const statusOptions = ref([]);
const SKELETON_ROWS = [...Array(10).keys()]
  .map(i => ({ key: `skeleton-${i}`, data: {}}));

onMounted(async () => {
  try {
    const [resultsResp, statusesResp] = await Promise.all([
      axios.get('/api/results'),
      axios.get('/api/statuses'),
    ]);
    results.value = resultsResp.data;
    statusOptions.value = statusesResp.data;
  } finally {
    loading.value = false;
  }
});

const statusBadgeClasses = {
  PARSED: `
  bg-green-100
  text-green-800
  ring-green-300/50
  dark:bg-green-900/50
  dark:text-green-300
  dark:ring-green-700/50`,

  INCOMPLETE: `
  bg-zinc-100
  text-zinc-800
  ring-zinc-300/50
  dark:bg-zinc-900/50
  dark:text-zinc-300
  dark:ring-zinc-700/50`,

  CORRUPTED: `
  bg-red-100
  text-red-800
  ring-red-300/50
  dark:bg-red-900/50
  dark:text-red-300
  dark:ring-red-700/50`,
};
const getStatusBadgeClass = (status) => {
  const badgeClass = statusBadgeClasses[status];
  if (badgeClass) {
    return `px-2 py-1 rounded-full text-xs ring-1 ${badgeClass}`;
  }
  return '';
};

const filters = ref({
  status: null,
  fileName: '',
  patientCode: '',
  patientName: '',
  startDateTime: null,
  durationSec:  { min: null, max: null },
  annotations:  { min: null, max: null },
});

const textFilterMatches = (row, filter) => {
    const text = filters.value[filter]?.toLowerCase();
    return !text?.length || row[filter]?.toLowerCase().includes(text);
};

const rangeMatches = (val, { min, max }) =>
  (min == null || val >= min)
  && (max == null || val <= max);

//filter matchers are defined here, these functions will be called to check if a row should be displayed
const filterMatchers = {
  status: (row) => !filters.value.status || row.status === filters.value.status,
  fileName: (row) => textFilterMatches(row, 'fileName'),
  patientCode: (row) => textFilterMatches(row, 'patientCode'),
  patientName: (row) => textFilterMatches(row, 'patientName'),
  startDateTime: (row) => {
    const [from, to] = filters.value.startDateTime ?? [];
    if (from || to) {
      const val = row.startDateTime ? new Date(row.startDateTime) : null;
      return (!from || val > from) && (!to || val < to);
    }
    return true;
  },
  durationSec: (row) => rangeMatches(row.durationSec, filters.value.durationSec),
  annotations: (row) => rangeMatches(row.annotations, filters.value.annotations),
}

//calls all filter matcher functions, row will be displayed only if neither evaluates to false
const filterMatches = (row) => {
  for (const [_, matcher] of Object.entries(filterMatchers)) {
    if (!matcher(row)) {
      return false;
    }
  }
  return true;
}

//primevue tree table needs the following format: { key, data, children }
const nodes = computed(() => results.value.map((row, i) => {
  //children are "Channels" and "Errors" for each parsed data row
  const children = [];
  if (row.errors?.length) {
    children.push({
      key: `${i}-errors`,
      data: { statusName: "Errors" },
      children: row.errors?.map((s, j) => ({
        key: `${i}-errors-${j}`,
        data: { fileName: s }
      })) ?? []
    });
  }
  if (row.signalData?.length) {
    children.push({
      key: `${i}-channels`,
      data: { statusName: `Channels (${row.signals})` },
      children: row.signalData?.map((s, j) => ({
        key: `${i}-channels-${j}`,
        data: { fileName: s.name, patientCode: s.type }
      })) ?? []
    });
  }
  return {
    key: `${i}`,
    data: row,
    children: children,
  };
}));

//separate "computed" running on each change in filters ref
const filteredNodes = computed(() => nodes.value.filter(n => filterMatches(n.data)));

</script>

<template>
  <TreeTable
    class="m-6 border border-surface-200 dark:border-surface-700 rounded-xs"
    :value="loading ? SKELETON_ROWS : filteredNodes"
    removableSort
  >
    <template #empty>
      <p class="text-center">No files found.</p>
    </template>

    <Column field="status" header="Status" sortable expander filter filterMatchMode="equals">
      <template #body="{node}">
        <Skeleton v-if="loading" />
        <span v-else :class="getStatusBadgeClass(node.data.status)">
          {{ node.data.statusName }}
        </span>
      </template>
      <template #filter>
        <Select
          v-model="filters.status"
          :options="statusOptions"
          optionLabel="name"
          optionValue="status"
          showClear
          :disabled="loading"
          class="w-full"
        />
      </template>
    </Column>

    <Column field="fileName" header="File" sortable filter filterMatchMode="contains">
      <template #body="{node}">
        <Skeleton v-if="loading" />
        <span v-else>{{ node.data.fileName }}</span>
      </template>
      <template #filter>
        <InputText v-model="filters.fileName" type="text" :disabled="loading" />
      </template>
    </Column>

    <Column field="patientCode" header="Identifier" sortable filter filterMatchMode="contains">
      <template #body="{node}">
        <Skeleton v-if="loading" />
        <span v-else>{{ node.data.patientCode }}</span>
      </template>
      <template #filter>
        <InputText v-model="filters.patientCode" type="text" :disabled="loading" />
      </template>
    </Column>
    <Column field="patientName" header="Patient name" sortable filter filterMatchMode="contains">
      <template #body="{node}">
        <Skeleton v-if="loading" />
        <span v-else>{{ node.data.patientName }}</span>
      </template>
      <template #filter>
        <InputText v-model="filters.patientName" type="text" :disabled="loading" />
      </template>
    </Column>
    <Column field="startDateTime" header="Recording time" sortable filter>
      <template #body="{node}">
        <Skeleton v-if="loading" />
        <template v-else>{{ node.data.startDateTime ? new Date(node.data.startDateTime).toLocaleString() : '' }}</template>
      </template>
      <template #filter>
        <DatePicker v-model="filters.startDateTime" selectionMode="range" hourFormat="24" showClear :disabled="loading" />
      </template>
    </Column>
    <Column field="durationSec" header="Recording length (sec.)" sortable filter>
      <template #body="{node}">
        <Skeleton v-if="loading" />
        <span v-else>{{ node.data.durationSec }}</span>
      </template>
      <template #filter>
        <div class="flex gap-1">
          <InputNumber v-model="filters.durationSec.min" :min="0" :inputClass="'w-[7rem]'" showClear :disabled="loading" />
          <InputNumber v-model="filters.durationSec.max" :min="0" :inputClass="'w-[7rem]'" showClear :disabled="loading" />
        </div>
      </template>
    </Column>
    <Column field="annotations" header="Annotations" sortable filter>
      <template #body="{node}">
        <Skeleton v-if="loading" />
        <span v-else>{{ node.data.annotations }}</span>
      </template>
      <template #filter>
        <div class="flex gap-1">
          <InputNumber v-model="filters.annotations.min" :min="0" :inputClass="'w-[7rem]'" showClear :disabled="loading" />
          <InputNumber v-model="filters.annotations.max" :min="0" :inputClass="'w-[7rem]'" showClear :disabled="loading" />
        </div>
      </template>
    </Column>
  </TreeTable>
</template>

<style scoped>
</style>
