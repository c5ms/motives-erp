import { computed, type ComputedRef, type MaybeRef, reactive, toValue } from 'vue';
import XEUtils from 'xe-utils/ctor';

export class EditableItem<T> {
  isNew?: boolean;
  isEditing?: boolean;
  isChanged?: boolean;
  isDeleted?: boolean;
  original?: T;
  item: T;

  constructor(original: T) {
    this.original = original;
    this.item = XEUtils.clone(original, true);
    this.isNew = false;
    this.isEditing = false;
    this.isChanged = false;
    this.isDeleted = false;
  }

  merge(data: T) {
    XEUtils.merge(this.original, data);
    XEUtils.merge(this.item, data);
    this.isEditing = false;
    this.isChanged = false;
    this.isDeleted = false;
    this.isNew = false;
  }
}

interface useArrayEditorReturn<T> {
  markChanged: (item: MaybeRef<EditableItem<T>>) => void;
  markDeleted: (item: MaybeRef<EditableItem<T>>) => void;
  startEdit: (item: MaybeRef<EditableItem<T>>) => void;
  endEdit: (item: MaybeRef<EditableItem<T>>) => void;
  startEditAll: () => void;
  addItem: (newItem: T) => void;
  deleteItem: (newItem: MaybeRef<EditableItem<T>>) => void;
  insertItem: (idx: number, newItem: T) => void;
  initial: (initialItems: MaybeRef<T[]>) => void;
  getChangedItems: () => { changed: T[]; deleted: T[] };
  merge: () => void;
  restore: () => void;
  editableItems: EditableItem<T>[];
  isAnyEditing: ComputedRef<boolean>;
  isAnyChange: ComputedRef<boolean>;
}

export function useArrayEditor<T>(items: MaybeRef<T[]>) {
  let originalItems = [] as T[];
  const editableItems = reactive([]) as EditableItem<T>[];

  const markChanged = (item: MaybeRef<EditableItem<T>>) => {
    item = toValue(item);
    item.isEditing = true;
    item.isChanged = true;
  };

  const markDeleted = (item: MaybeRef<EditableItem<T>>) => {
    item = toValue(item);
    item.isDeleted = true;
    item.isChanged = false;
    item.isEditing = false;
    // todo 仔细测试这个功能：如果编辑项目是新增的，则直接删除掉
    if (item.isNew) {
      XEUtils.remove(editableItems, g => item === g);
    }
  };

  const startEdit = (item: MaybeRef<EditableItem<T>>) => {
    item = toValue(item);
    if (!item.isEditing) {
      item.isEditing = true;
      item.isChanged = false;
      item.isDeleted = false;
    }
  };

  const endEdit = (item: MaybeRef<EditableItem<T>>) => {
    item = toValue(item);
    item.isEditing = false;
    item.isChanged = false;
    item.isDeleted = false;
  };

  const startEditAll = () => {
    editableItems.forEach(startEdit);
  };

  const createItem = (newItem: T) => {
    const newEditableItem = new EditableItem(newItem);
    newEditableItem.isNew = true;
    newEditableItem.isEditing = true;
    newEditableItem.isChanged = true;
    return newEditableItem;
  };

  const addItem = (newItem: T) => {
    const newEditableItem = reactive(new EditableItem(newItem)) as EditableItem<T>;
    newEditableItem.isNew = true;
    newEditableItem.isEditing = true;
    newEditableItem.isChanged = true;
    editableItems.push(newEditableItem);
  };

  const insertItem = (idx: number, newItem: T) => {
    const newEditableItem = reactive(new EditableItem(newItem)) as EditableItem<T>;
    newEditableItem.isNew = true;
    newEditableItem.isEditing = true;
    newEditableItem.isChanged = true;
    editableItems.splice(idx, 0, newEditableItem);
  };

  const deleteItem = (existingItem: MaybeRef<EditableItem<T>>) => {
    // 直接从表格中删除这个项目
    XEUtils.remove(editableItems, item => item === existingItem);
  };

  const getChang = () => {
    return {
      changed: editableItems.filter(item => !item.isDeleted).filter(item => item.isEditing),
      deleted: editableItems.filter(item => !item.isNew).filter(item => item.isDeleted),
    };
  };

  const getChangedItems = () => {
    const change = getChang();
    return {
      changed: change.changed.map(item => item.item),
      deleted: change.deleted.map(item => item.item),
    };
  };

  const merge = () => {
    for (const element of [...editableItems]) {
      if (element.isNew) {
        originalItems.push(element.original!);
      }

      if (element.isDeleted) {
        XEUtils.remove(originalItems, item => item === element.original);
        XEUtils.remove(editableItems, item => item === element);
      }

      if (element.isChanged) {
        XEUtils.merge(element.original, element.item);
      }

      element.isEditing = false;
      element.isChanged = false;
      element.isDeleted = false;
      element.isNew = false;
    }

    XEUtils.merge(
      originalItems,
      editableItems.map(item => item.original),
    );
  };

  const restore = () => {
    for (const element of [...editableItems]) {
      XEUtils.merge(element.item, element.original);

      if (element.isNew) {
        XEUtils.remove(editableItems, item => item === element);
      }

      element.isEditing = false;
      element.isChanged = false;
      element.isDeleted = false;
      element.isNew = false;
    }
  };

  const isAnyEditing = computed(() => {
    return editableItems.filter(item => item.isEditing || item.isDeleted).length > 0;
  });

  const isAnyChange = computed(() => {
    return editableItems.filter(item => item.isChanged || item.isDeleted).length > 0;
  });

  const initial = (initialItems: MaybeRef<T[]>) => {
    originalItems = toValue(initialItems);
    editableItems.splice(0, editableItems.length);
    editableItems.push(...originalItems.map(item => reactive(new EditableItem(item)) as EditableItem<T>));
  };

  initial(items);

  return <useArrayEditorReturn<T>>{
    markChanged,
    markDeleted,
    startEdit,
    endEdit,
    startEditAll,
    addItem,
    deleteItem,
    insertItem,
    getChangedItems,
    merge,
    restore,
    initial,
    editableItems,
    isAnyEditing,
    isAnyChange,
  };
}
